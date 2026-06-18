# ---- Hyperlocal Service Marketplace ----
# Add project-specific ProGuard rules here.

# Retrofit + Gson: keep all model DTOs so Gson can deserialize them at runtime
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes EnclosingMethod
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep class com.hyperlocal.app.auth.data.remote.dto.** { *; }
-keep class com.hyperlocal.app.common.network.ApiErrorBody { *; }

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**
-keep class okhttp3.** { *; }

# Retrofit
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-keepattributes Exceptions

# Hilt / Dagger
-dontwarn dagger.hilt.**
-keep class dagger.hilt.** { *; }

# AndroidX Security (EncryptedSharedPreferences)
-keep class androidx.security.crypto.** { *; }

# Google Maps
-keep class com.google.android.gms.maps.** { *; }
