package bf.soumlankoande.carn_dett26.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceManager {

    private static final String PREF_NAME = "app_settings";
    private static final String DARK_MODE = "dark_mode";
    private static final String NOTIFICATIONS = "notifications";

    public static void setDarkMode(Context context, boolean enabled) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().putBoolean(DARK_MODE, enabled).apply();
    }

    public static boolean isDarkMode(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .getBoolean(DARK_MODE, false);
    }

    public static void setNotifications(Context context, boolean enabled) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit().putBoolean(NOTIFICATIONS, enabled).apply();
    }

    public static boolean isNotificationsEnabled(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .getBoolean(NOTIFICATIONS, true);
    }
}