-keepattributes SourceFile, LineNumberTable
-renamesourcefileattribute SourceFile

-dontwarn androidx.compose.animation.tooling.**
-dontwarn androidx.window.extensions.**
-dontwarn androidx.window.sidecar.**

# Transitive androidx.work:work-runtime:2.7.0 (from play-services-ads) pulls in
# androidx.room:room-runtime:2.2.5 whose consumer rules omit `<init>()` under R8 Full Mode.
-keep class * extends androidx.room.RoomDatabase {
    <init>();
}
-keep class * extends androidx.work.InputMerger {
    <init>();
}
