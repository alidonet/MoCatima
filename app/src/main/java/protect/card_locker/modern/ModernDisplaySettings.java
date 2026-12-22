package protect.card_locker.modern;

import android.content.Context;
import android.content.SharedPreferences;

import protect.card_locker.preferences.Settings;

public final class ModernDisplaySettings {
    public static final int CLASSIC = 0;
    public static final int LIST = 1;
    public static final int GRID = 2;

    private ModernDisplaySettings() {}

    public static int getMode(Context context) {
        SharedPreferences preferences = context.getSharedPreferences("modern_display", Context.MODE_PRIVATE);
        // Preserve the mode saved before Modern Grid was introduced.
        return preferences.getInt("mode", preferences.getBoolean("modern_list", false) ? LIST : CLASSIC);
    }

    public static void setMode(Context context, int mode) {
        context.getSharedPreferences("modern_display", Context.MODE_PRIVATE)
                .edit().putInt("mode", mode).apply();
    }

    public static int getColumnCount(Context context) {
        return switch (getMode(context)) {
            case LIST -> 1;
            case GRID -> 2;
            default -> new Settings(context).getPreferredColumnCount();
        };
    }

    public static boolean isEnabled(Context context) {
        return getMode(context) != CLASSIC;
    }

    public static void setEnabled(Context context, boolean enabled) {
        setMode(context, enabled ? LIST : CLASSIC);
    }
}
