-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

-keepattributes JavascriptInterface
-keepattributes *Annotation*

-dontwarn com.razorpay.**
-keep class com.razorpay.** {*;}

-keepclasseswithmembers class * {
  public void onPayment*(...);
}

# Retrofit + Gson
-keepattributes Signature
-keepattributes Exceptions
-keep class com.code.files.network.model.** { *; }
-keep class com.code.files.models.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# OkHttp
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }

# Picasso
-dontwarn com.squareup.okhttp.**

# Facebook SDK
-keep class com.facebook.** { *; }
-dontwarn com.facebook.**

# OneSignal
-dontwarn com.onesignal.**

# Stripe
-keep class com.stripe.** { *; }
-dontwarn com.stripe.**

# Firebase
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**

# AppLovin
-keep class com.applovin.** { *; }
-dontwarn com.applovin.**

# Unity Ads
-keep class com.unity3d.** { *; }
-dontwarn com.unity3d.**

# Media3 / ExoPlayer
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# Room
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# JNI native methods
-keepclasseswithmembernames class * {
    native <methods>;
}
