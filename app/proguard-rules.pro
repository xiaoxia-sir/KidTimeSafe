# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *

# Gson
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.kidtimesafe.data.db.entity.** { *; }
-keep class com.kidtimesafe.domain.model.** { *; }
