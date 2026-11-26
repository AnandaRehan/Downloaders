# Project-specific R8 rules. Default Android and library consumer rules apply automatically.
-keep public class com.ehan.downloaders.Downloaders {
    public <init>();
    public com.ehan.downloaders.data.UserPreferencesRepository userPreferencesRepository;
    public *** getUserPreferencesRepository();
}
