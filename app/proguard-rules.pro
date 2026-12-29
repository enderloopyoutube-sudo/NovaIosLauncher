# Nova iOS Launcher ProGuard / R8 Rules

# Keep Kotlinx Serialization models
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.nova.ioslauncher.domain.**$$serializer { *; }
-keepclassmembers class com.nova.ioslauncher.domain.** {
    *** Companion;
}
-keepclasseswithmembers class com.nova.ioslauncher.domain.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep Room entities & DAOs
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Keep NotificationListener & Accessibility services
-keep public class * extends android.service.notification.NotificationListenerService
-keep public class * extends android.accessibilityservice.AccessibilityService
