# Expressive Notes ships without minification (isMinifyEnabled = false),
# so no custom ProGuard rules are required for v1.0. If R8 is enabled later,
# keep Room's generated implementations:
# -keep class * extends androidx.room.RoomDatabase
# -keep @androidx.room.Entity class *
