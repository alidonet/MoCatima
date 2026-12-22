package protect.card_locker;

import static org.junit.Assert.assertEquals;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.core.app.ApplicationProvider;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import protect.card_locker.modern.ModernDisplaySettings;
import protect.card_locker.preferences.Settings;

@RunWith(RobolectricTestRunner.class)
public class ModernDisplaySettingsTest {
    private final Context context = ApplicationProvider.getApplicationContext();
    private final SharedPreferences preferences = context.getSharedPreferences("modern_display", Context.MODE_PRIVATE);

    @Before
    @After
    public void clearMode() {
        preferences.edit().clear().commit();
    }

    @Test
    public void readsExistingListPreference() {
        assertEquals(ModernDisplaySettings.CLASSIC, ModernDisplaySettings.getMode(context));
        preferences.edit().putBoolean("modern_list", true).commit();
        assertEquals(ModernDisplaySettings.LIST, ModernDisplaySettings.getMode(context));
        assertEquals(1, ModernDisplaySettings.getColumnCount(context));
    }

    @Test
    public void explicitModeOverridesLegacyPreference() {
        preferences.edit().putBoolean("modern_list", true).commit();
        ModernDisplaySettings.setMode(context, ModernDisplaySettings.GRID);
        assertEquals(ModernDisplaySettings.GRID, ModernDisplaySettings.getMode(context));
        assertEquals(2, ModernDisplaySettings.getColumnCount(context));
        ModernDisplaySettings.setMode(context, ModernDisplaySettings.CLASSIC);
        assertEquals(new Settings(context).getPreferredColumnCount(), ModernDisplaySettings.getColumnCount(context));
    }
}
