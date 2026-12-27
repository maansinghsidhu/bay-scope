# Keep Kotlin Serialization models, serializers & enums under R8 Full Mode
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keep,includedescriptorclasses class com.northfield.bayscope.domain.** { *; }
-keepclassmembers class com.northfield.bayscope.domain.**$Companion {
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclassmembers class kotlinx.serialization.internal.** { *; }

# Room Database, generated _Impl constructor, Entities, DAOs & query projections
-keep class * extends androidx.room.RoomDatabase {
    <init>(...);
}
-keep class com.northfield.bayscope.data.local.** { *; }
-dontwarn androidx.room.**

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }

# Firebase AI Logic, Auth & Firestore
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }

# AndroidX Credential Manager, Google ID & Play Services Auth
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-keep class com.google.android.gms.auth.** { *; }

# Jetpack Glance AppWidget
-keep class androidx.glance.** { *; }
-keep class com.northfield.bayscope.widget.** { *; }
