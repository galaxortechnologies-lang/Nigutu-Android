# Nigutu release rules.
# Minification is disabled for 0.1.0; these rules keep the libraries used by the
# app intact when it is switched on later.

-keepattributes *Annotation*
-keepclassmembers class kotlinx.coroutines.** { volatile <fields>; }
-dontwarn org.jetbrains.annotations.**

# Media3 / ExoPlayer
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# Room generated implementations
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
