# ProGuard / R8 rules for Shift (Personal Optimized Release)
# Keep R8 tree-shaking, inlining, and resource shrinking active while keeping readable symbol names
-dontobfuscate

# Preserve annotations & metadata needed by Kotlinx Serialization and Coroutines
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault,Signature,InnerClasses,EnclosingMethod

# Keep Shift data models & remote catalog models (used by Kotlinx Serialization)
-keep class com.dipesht16.riftwalls.data.model.** { *; }
-keep class com.dipesht16.riftwalls.data.repository.** { *; }

# Keep ML Kit Subject Segmentation & Firebase ComponentRegistrar dependency injection
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.internal.mlkit_vision_subject_segmentation.** { *; }
-keep class com.google.firebase.components.** { *; }
-keep class * implements com.google.firebase.components.ComponentRegistrar { *; }
-keepnames class * implements com.google.firebase.components.ComponentRegistrar
-dontwarn com.google.mlkit.**
-dontwarn com.google.firebase.components.**

# Suppress benign warnings for optional third-party/JVM classes in R8 full mode (OkHttp / Coil / Annotations)
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**
-dontwarn javax.annotation.**
-dontwarn org.codehaus.mojo.animal_sniffer.**

# Strip verbose & debug logging from release hot paths (keeps Log.w and Log.e)
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}
