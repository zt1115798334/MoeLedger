# ==========================================
# MoeLedger ProGuard Rules
# ==========================================

# ==========================================
# General Rules
# ==========================================

# Keep attributes
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable
-keepattributes Exceptions,InnerClasses

# Keep R8 from stripping away information needed for debug
-renamesourcefileattribute SourceFile

# ==========================================
# Kotlin
# ==========================================

# Keep Kotlin metadata
-keep class kotlin.Metadata { *; }
-keepclassmembers class kotlin.Metadata {
    public <methods>;
}

# Keep kotlinx.serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.moeteam.moeledger.**$$serializer { *; }
-keepclassmembers class com.moeteam.moeledger.** {
    *** Companion;
}
-keepclasseswithmembers class com.moeteam.moeledger.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# ==========================================
# Room
# ==========================================

# Keep Room entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Keep Room DAOs
-keep @androidx.room.Dao class *
-keepclassmembers class * {
    @androidx.room.Dao <methods>;
}

# Keep Room TypeConverters
-keep class * extends androidx.room.TypeConverter
-keepclassmembers class * {
    @androidx.room.TypeConverter <methods>;
}

# ==========================================
# Retrofit
# ==========================================

# Keep Retrofit interfaces
-keep,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
-dontwarn javax.annotation.**
-dontwarn kotlin.Unit
-dontwarn retrofit2.KotlinExtensions
-dontwarn retrofit2.KotlinExtensions$*

# Keep Retrofit response classes
-keep class retrofit2.Response { *; }
-keep class retrofit2.http.* { *; }

# ==========================================
# OkHttp
# ==========================================

-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-keepnames class okhttp3.internal.publicsuffix.PublicSuffixDatabase
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }
-keepnames class okhttp3.internal.** { *; }

# ==========================================
# Kotlinx Serialization
# ==========================================

-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.moeteam.moeledger.**$$serializer { *; }
-keepclassmembers class com.moeteam.moeledger.** {
    *** Companion;
}
-keepclasseswithmembers class com.moeteam.moeledger.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# ==========================================
# Hilt
# ==========================================

-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$ViewWithFragmentActivityContextWrapper { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$ViewContextWrapper { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$ViewWithFragmentActivityContextWrapper { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$ViewContextWrapper { *; }

# ==========================================
# Glide
# ==========================================

-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule {
    <init>(...);
}
-keep public enum com.bumptech.glide.load.ImageHeaderParser$** {
    **[] $VALUES;
    public *;
}
-keep class com.bumptech.glide.load.data.ParcelFileDescriptorRewinder$InternalRewinder {
    *** rewind();
}

# ==========================================
# Coroutines
# ==========================================

-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# ==========================================
# AndroidX
# ==========================================

-keep class * extends androidx.lifecycle.ViewModel { *; }
-keep class * extends androidx.lifecycle.AndroidViewModel { *; }
-keepclassmembers class * {
    @androidx.lifecycle.* <fields>;
    @androidx.lifecycle.* <methods>;
}

# Keep Navigation
-keepnames class * extends android.os.Parcelable
-keepnames class * extends java.io.Serializable

# ==========================================
# Apache POI
# ==========================================

-keep class org.apache.poi.** { *; }
-keep class org.apache.xmlbeans.** { *; }
-keep class org.openxmlformats.** { *; }
-dontwarn org.apache.poi.**
-dontwarn org.apache.xmlbeans.**
-dontwarn org.openxmlformats.**

# ==========================================
# Firebase
# ==========================================

-keep class com.google.firebase.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**

# ==========================================
# DataStore
# ==========================================

-keep class * extends androidx.datastore.core.CorruptionException
-keep class * extends androidx.datastore.preferences.core.Preferences$Key

# ==========================================
# Security Crypto
# ==========================================

-keep class androidx.security.crypto.** { *; }
-keep class com.google.android.material.crypto.** { *; }

# ==========================================
# Coil
# ==========================================

-keep class coil.** { *; }
-dontwarn coil.**

# ==========================================
# WorkManager
# ==========================================

-keep class * extends androidx.work.Worker
-keep class * extends androidx.work.ListenableWorker
-keepclassmembers class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# ==========================================
# Custom Rules
# ==========================================

# Keep entity classes for Room
-keep class com.moeteam.moeledger.**.entity.** { *; }
-keep class com.moeteam.moeledger.**.model.** { *; }

# Keep API interfaces
-keep class com.moeteam.moeledger.**.api.** { *; }

# Keep DTOs
-keep class com.moeteam.moeledger.**.dto.** { *; }

# Keep UseCases
-keep class com.moeteam.moeledger.**.usecase.** { *; }

# Keep Repositories
-keep class com.moeteam.moeledger.**.repository.** { *; }
