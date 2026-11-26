# Project-specific R8 rules. Default Android and library consumer rules apply automatically.
-keep public class com.ehan.downloaders.Downloaders {
    public <init>();
    public com.ehan.downloaders.data.UserPreferencesRepository userPreferencesRepository;
    public *** getUserPreferencesRepository();
}
# Pertahankan semua data class dan model di dalam project Anda
-keep class com.ehan.downloaders.data.** { *; }
-keep class com.ehan.downloaders.model.** { *; }
-keep class com.ehan.downloaders.ui.** { *; }

# Jika menggunakan Jetpack DataStore / Preferences
-keepclassmembers class * extends androidx.datastore.preferences.core.Preferences {
    *;
}
