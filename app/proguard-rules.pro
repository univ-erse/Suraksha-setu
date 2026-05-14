# Keep Room generated DAOs/Database
-keep class androidx.room.** { *; }

# Keep coroutine internals
-keepclassmembers class kotlinx.coroutines.internal.MainDispatcherFactory { *; }

# Keep our entities (Room reflection)
-keep class com.setu.app.data.** { *; }
