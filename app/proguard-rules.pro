# Keep Kotlin Serialization models & companion serializers
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
-keep,includedescriptorclasses class com.northfield.bayscope.domain.**$$serializer { *; }
-keepclassmembers class com.northfield.bayscope.domain.** {
    *** Companion;
}
-keep,includedescriptorclasses class com.northfield.bayscope.data.**$$serializer { *; }
-keepclassmembers class com.northfield.bayscope.data.** {
    *** Companion;
}

# Room Database & Entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keepclassmembers class * {
    @androidx.room.* <methods>;
}

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }

# Firebase AI Logic, Auth & Firestore
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }

# AndroidX Credential Manager & Google ID
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Glance AppWidget
-keep class com.northfield.bayscope.widget.** { *; }
