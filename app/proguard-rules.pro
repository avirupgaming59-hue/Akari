# Proguard rules for AKARI
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
-keepclassmembers class * {
    @androidx.annotation.Keep <fields>;
    @androidx.annotation.Keep <methods>;
}
-keep class com.example.data.cloud.** { *; }
-keep class com.example.universal.** { *; }
-keep class com.example.model.** { *; }
-dontwarn com.google.errorprone.annotations.**
