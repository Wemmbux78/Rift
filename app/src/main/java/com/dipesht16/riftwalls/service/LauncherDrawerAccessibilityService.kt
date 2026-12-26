package com.dipesht16.riftwalls.service

import android.accessibilityservice.AccessibilityService
import android.app.KeyguardManager
import android.content.Context
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.dipesht16.riftwalls.data.model.WallpaperConfig
import java.util.concurrent.CopyOnWriteArraySet

/** In-process link between the accessibility service and the live wallpaper. */
object LauncherDrawerBridge {
    @Volatile var isOverlayOpen: Boolean = false
    @Volatile var lastStateLabel: String = "Idle"
    @Volatile var lastOverlayLabel: String = "None yet"
    @Volatile var lastSeenIds: String = ""

    private val listeners = CopyOnWriteArraySet<(Boolean) -> Unit>()
    private val main = Handler(Looper.getMainLooper())

    fun addListener(listener: (Boolean) -> Unit) {
        listeners.add(listener)
    }

    fun removeListener(listener: (Boolean) -> Unit) {
        listeners.remove(listener)
    }

    fun report(open: Boolean, label: String) {
        isOverlayOpen = open
        lastStateLabel = label
        main.post { listeners.forEach { it(isOverlayOpen) } }
    }
}

/** Watches only One UI Home to tell whether the drawer or another overlay is showing. */
class LauncherDrawerAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var lastScanMs = 0L
    private val rescan = Runnable { if (canRun()) scan(null) }

    private fun canRun(): Boolean {
        val prefs = getSharedPreferences(WallpaperConfig.PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean("homeHideInDrawer", false)) return false
        if ((getSystemService(Context.POWER_SERVICE) as? PowerManager)?.isInteractive == false) return false
        return (getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager)?.isKeyguardLocked != true
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || !canRun()) return
        if (event.packageName?.toString() != LAUNCHER) return
        val stateChange = event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
        val now = SystemClock.uptimeMillis()
        handler.removeCallbacks(rescan)
        if (stateChange || now - lastScanMs >= 60L) {
            scan(if (stateChange) event else null)
            // One follow-up after the launcher animation has settled
            handler.postDelayed(rescan, 350L)
        } else {
            // Don't lose the last change of a burst
            handler.postDelayed(rescan, 70L)
        }
    }

    private fun scan(event: AccessibilityEvent?) {
        lastScanMs = SystemClock.uptimeMillis()
        try {
            val root = rootInActiveWindow ?: return
            if (root.packageName?.toString() != LAUNCHER) return

            val screenW = resources.displayMetrics.widthPixels
            val screenH = resources.displayMetrics.heightPixels
            val bounds = Rect()
            var overlay: String? = null
            var overlayId = ""
            var home = false
            val seen = LinkedHashSet<String>()

            val queue = ArrayDeque<Pair<AccessibilityNodeInfo, Int>>()
            queue.add(root to 0)
            var count = 0
            while (queue.isNotEmpty() && count < 100 && overlay == null) {
                val (node, depth) = queue.removeFirst()
                count++
                if (!node.isVisibleToUser) continue

                val id = node.viewIdResourceName
                    ?.takeIf { it.startsWith("$LAUNCHER:id/") }
                    ?.substringAfter(":id/")?.lowercase() ?: ""
                val cls = node.className?.toString()?.substringAfterLast('.')?.lowercase() ?: ""
                val desc = node.contentDescription?.toString()?.lowercase() ?: ""

                node.getBoundsInScreen(bounds)
                // Small items (search pill, folder icon, Apps button) are not overlays
                val large = bounds.width() >= screenW / 2 && bounds.height() >= screenH / 5
                if (large) {
                    if (id.isNotEmpty() && seen.size < 8) seen.add(id)
                    overlay = classify("$id $cls $desc")
                    if (overlay != null) overlayId = id.ifEmpty { cls }
                }
                if (HOME_IDS.any { id.contains(it) } || desc.startsWith("home screen")) home = true

                if (depth < 9) {
                    for (i in 0 until node.childCount) {
                        node.getChild(i)?.let { queue.add(it to depth + 1) }
                    }
                }
            }

            if (overlay == null && event != null) {
                val words = (event.text.joinToString(" ") + " " + (event.contentDescription ?: "")).lowercase()
                overlay = EVENT_WORDS.entries.firstOrNull { words.contains(it.key) }?.value
                if (overlay != null) overlayId = "announcement"
            }

            LauncherDrawerBridge.lastSeenIds = seen.joinToString(", ")
            val found = overlay
            if (found != null) {
                LauncherDrawerBridge.lastOverlayLabel = "$found ($overlayId)"
                LauncherDrawerBridge.report(true, found)
            } else if (home) {
                LauncherDrawerBridge.report(false, "Home")
            }
        } catch (_: Exception) {
        }
    }

    private fun classify(text: String): String? =
        OVERLAYS.firstOrNull { (keys, _) -> keys.any { text.contains(it) } }?.second

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        handler.removeCallbacks(rescan)
        LauncherDrawerBridge.report(false, "Idle")
        super.onDestroy()
    }

    private companion object {
        const val LAUNCHER = "com.sec.android.app.launcher"
        val OVERLAYS = listOf(
            listOf("folder_content", "folder_container", "folder_panel", "openfolder") to "Folder",
            listOf("recents_view", "recentsview", "task_view", "taskview", "overview_panel") to "Recents",
            listOf("widget_picker", "widget_list", "widgets_view") to "Widgets",
            listOf("home_edit", "edit_mode", "overview_mode") to "Edit Mode",
            listOf("app_search", "search_bar", "finder") to "Search",
            listOf(
                "apps_view", "apps_content", "all_apps", "allapps", "apps_grid", "apps_list",
                "apps_picker", "apps_container", "appsview", "apps screen", "app drawer"
            ) to "App Drawer"
        )
        val HOME_IDS = listOf("workspace", "hotseat", "home_screen", "cell_layout")
        val EVENT_WORDS = mapOf(
            "apps screen" to "App Drawer",
            "apps list" to "App Drawer",
            "recent apps" to "Recents"
        )
    }
}
