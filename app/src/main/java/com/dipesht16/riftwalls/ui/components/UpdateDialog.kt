package com.dipesht16.riftwalls.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dipesht16.riftwalls.R
import com.dipesht16.riftwalls.data.repository.AppUpdateInfo
import com.dipesht16.riftwalls.data.repository.AppUpdater
import com.dipesht16.riftwalls.ui.theme.AppColors

@Composable
fun AppUpdateDialog(
    info: AppUpdateInfo,
    errorMessage: String?,
    onInstallClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val abiLabel = remember(info) { AppUpdater.selectedAbiLabel(info) }
    var isExpanded by remember(info.versionCode) { mutableStateOf(false) }
    var canExpand by remember(info.versionCode) { mutableStateOf(false) }

    val defaultNotes = stringResource(R.string.update_default_notes)
    val notes = remember(info.changelog, defaultNotes) {
        info.changelog.ifBlank { defaultNotes }
    }

    val dialogShape = RoundedCornerShape(26.dp)

    Dialog(
        onDismissRequest = {
            if (!info.forceUpdate) onDismiss()
        },
        properties = DialogProperties(
            dismissOnBackPress = !info.forceUpdate,
            dismissOnClickOutside = !info.forceUpdate
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 24.dp,
                    shape = dialogShape,
                    ambientColor = Color.Black.copy(alpha = 0.55f),
                    spotColor = Color.Black.copy(alpha = 0.55f)
                )
                .clip(dialogShape)
                .background(Color(0xFF0D0E14).copy(alpha = 0.88f))
                .border(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.72f),
                            Color.White.copy(alpha = 0.18f),
                            Color.White.copy(alpha = 0.14f),
                            Color.White.copy(alpha = 0.48f)
                        )
                    ),
                    shape = dialogShape
                )
                .padding(20.dp)
        ) {
            // Header
            Text(
                text = stringResource(R.string.update_available_title, info.versionName),
                color = AppColors.TextPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.09f))
                    .border(
                        width = 0.8.dp,
                        color = Color.White.copy(alpha = 0.20f),
                        shape = RoundedCornerShape(50)
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = stringResource(R.string.update_optimized_for, abiLabel),
                    color = AppColors.TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Release Description Card with Show More / Show Less
            val notesShape = RoundedCornerShape(16.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(notesShape)
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(
                        width = 0.8.dp,
                        color = Color.White.copy(alpha = 0.14f),
                        shape = notesShape
                    )
                    .padding(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (isExpanded) {
                                Modifier
                                    .heightIn(max = 220.dp)
                                    .verticalScroll(rememberScrollState())
                            } else {
                                Modifier
                            }
                        )
                ) {
                    Text(
                        text = notes,
                        color = AppColors.TextSecondary,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        maxLines = if (isExpanded) Int.MAX_VALUE else 3,
                        overflow = TextOverflow.Ellipsis,
                        onTextLayout = { layoutResult ->
                            if (!isExpanded && layoutResult.hasVisualOverflow) {
                                canExpand = true
                            }
                        }
                    )
                }

                if (canExpand || isExpanded) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(if (isExpanded) R.string.action_show_less else R.string.action_show_more),
                        color = AppColors.AccentGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { isExpanded = !isExpanded }
                            .padding(vertical = 2.dp, horizontal = 4.dp)
                    )
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = errorMessage,
                    color = Color(0xFFFF6B6B),
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Liquid Glass Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!info.forceUpdate) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(
                                width = 0.9.dp,
                                color = Color.White.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(50)
                            )
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.action_later),
                            color = AppColors.TextSecondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1.4f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    AppColors.AccentGold.copy(alpha = 0.28f),
                                    AppColors.AccentGold.copy(alpha = 0.14f)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    AppColors.AccentGold.copy(alpha = 0.85f),
                                    Color.White.copy(alpha = 0.22f)
                                )
                            ),
                            shape = RoundedCornerShape(50)
                        )
                        .clickable(onClick = onInstallClick),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.update_download_btn),
                        color = AppColors.AccentGold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
