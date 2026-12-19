# PocketPal Release ProGuard / R8 Rules

# Preserve line numbers for crash stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve @Keep annotations and Firestore reflection metadata
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Firebase Firestore & Auth models serialized via reflection
-keep class com.example.data.PetProfile { *; }
-keep class com.example.data.ActivityLogEntry { *; }
-keep class com.example.data.PetModelsKt { *; }
-keep class com.google.firebase.Timestamp { *; }
-keep class com.google.firebase.firestore.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}
-keep @androidx.annotation.Keep class * { *; }

# Jetpack Credential Manager & Google Sign-In
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-dontwarn androidx.credentials.**

# Compose shared domain & sprite atlas data
-keep class com.aistudio.pocketpal.shared.** { *; }

# WorkManager workers instantiated by reflection
-keep class com.example.notifications.PetNotificationWorker { *; }
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Google Mobile Ads & User Messaging Platform (UMP)
-keep class com.google.android.gms.ads.** { *; }
-keep class com.google.android.ump.** { *; }
-dontwarn com.google.android.ump.**
