package protect.card_locker.cardview;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.preference.PreferenceManager;
import androidx.test.core.app.ApplicationProvider;

import com.google.zxing.BarcodeFormat;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;

import protect.card_locker.*;
import protect.card_locker.modern.ModernDisplaySettings;

@RunWith(RobolectricTestRunner.class)
public class ModernCardPresentationTest {
    private final Context context = ApplicationProvider.getApplicationContext();
    private DBHelper helper;
    private SQLiteDatabase database;
    private ActivityController<LoyaltyCardViewActivity> controller;
    private int cardId;
    private int otherId;

    @Before
    public void setUp() {
        ModernDisplaySettings.setMode(context, ModernDisplaySettings.LIST);
        helper = TestHelpers.getEmptyDb(context);
        database = helper.getWritableDatabase();
        cardId = insert("Modern card", CatimaBarcode.fromBarcode(BarcodeFormat.QR_CODE));
        otherId = insert("Other card", CatimaBarcode.fromBarcode(BarcodeFormat.CODE_128));
    }

    @After
    public void tearDown() {
        if (controller != null) {
            controller.pause().stop().destroy();
        }
        helper.close();
        ModernDisplaySettings.setMode(context, ModernDisplaySettings.CLASSIC);
    }

    @Test
    public void modernListHasMinimalPortraitLayoutAndKeepsBrightnessAndEditor() {
        LoyaltyCardViewActivity activity = launch();
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, activity.getRequestedOrientation());
        assertEquals(1f, activity.getWindow().getAttributes().screenBrightness, 0f);
        assertTrue((activity.getWindow().getAttributes().flags & WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) != 0);
        assertFalse(activity.findViewById(R.id.toolbar).isShown());
        assertFalse(activity.findViewById(R.id.bottom_app_bar).isShown());
        assertEquals("Modern card", ((TextView) activity.findViewById(R.id.modern_card_title)).getText().toString());
        activity.onMainImageTap();
        assertFalse(activity.isFullscreen);
        activity.findViewById(R.id.modern_edit).performClick();
        Intent editor = shadowOf(activity).getNextStartedActivity();
        assertEquals(LoyaltyCardEditActivity.class.getName(), editor.getComponent().getClassName());
        assertEquals(cardId, editor.getIntExtra(LoyaltyCardEditActivity.BUNDLE_ID, -1));
        assertTrue(editor.getBooleanExtra(LoyaltyCardEditActivity.BUNDLE_UPDATE, false));
    }

    @Test
    public void modernGridSwipesOnlyBetweenCurrentCardsMedia() throws Exception {
        ModernDisplaySettings.setMode(context, ModernDisplaySettings.GRID);
        saveImage(ImageLocationType.front);
        saveImage(ImageLocationType.back);
        PreferenceManager.getDefaultSharedPreferences(context).edit()
                .putBoolean(context.getString(R.string.settings_key_use_volume_keys_navigation), true).commit();
        LoyaltyCardViewActivity activity = launch();
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, activity.getRequestedOrientation());
        assertEquals(LoyaltyCardImageType.BARCODE, activity.cardNavigator.getCurrent());
        swipe(activity, true);
        assertEquals(LoyaltyCardImageType.IMAGE_FRONT, activity.cardNavigator.getCurrent());
        swipe(activity, true);
        assertEquals(LoyaltyCardImageType.IMAGE_BACK, activity.cardNavigator.getCurrent());
        swipe(activity, true);
        assertEquals(LoyaltyCardImageType.IMAGE_BACK, activity.cardNavigator.getCurrent());
        assertEquals(cardId, activity.loyaltyCardId);
        activity.onKeyDown(KeyEvent.KEYCODE_VOLUME_DOWN, new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_VOLUME_DOWN));
        assertEquals(cardId, activity.loyaltyCardId);
        swipe(activity, false);
        swipe(activity, false);
        swipe(activity, false);
        assertEquals(LoyaltyCardImageType.BARCODE, activity.cardNavigator.getCurrent());
        assertEquals(cardId, activity.loyaltyCardId);
        assertEquals(View.GONE, activity.findViewById(R.id.fullscreen_layout).getVisibility());
    }

    @Test
    public void thumbnailIsAvailableWhenNoSeparatePhotosExist() throws Exception {
        saveImage(ImageLocationType.icon);
        LoyaltyCardViewActivity activity = launch();
        swipe(activity, true);
        assertEquals(LoyaltyCardImageType.ICON, activity.cardNavigator.getCurrent());
        assertEquals(context.getString(R.string.thumbnailDescription), activity.findViewById(R.id.main_image).getContentDescription());
        assertEquals(View.GONE, activity.findViewById(R.id.main_image_description).getVisibility());
    }

    @Test
    public void numberOnlyCardAndDisabledBrightnessAreSupported() {
        int numberOnly = insert("Number only", null);
        cardId = numberOnly;
        PreferenceManager.getDefaultSharedPreferences(context).edit()
                .putBoolean(context.getString(R.string.settings_key_display_barcode_max_brightness), false).commit();
        LoyaltyCardViewActivity activity = launch();
        assertEquals(LoyaltyCardImageType.NONE, activity.cardNavigator.getCurrent());
        assertEquals(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE,
                activity.getWindow().getAttributes().screenBrightness, 0f);
        assertEquals("123456789012", ((TextView) activity.findViewById(R.id.main_image_description)).getText().toString());
        assertEquals(View.VISIBLE, activity.findViewById(R.id.modern_edit).getVisibility());
    }

    @Test
    public void classicKeepsItsOriginalScreenAndOrientation() {
        ModernDisplaySettings.setMode(context, ModernDisplaySettings.CLASSIC);
        LoyaltyCardViewActivity activity = launch();
        assertNull(activity.findViewById(R.id.modern_presentation));
        assertEquals(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED, activity.getRequestedOrientation());
        assertTrue(activity.findViewById(R.id.bottom_app_bar).isShown());
        activity.onMainImageTap();
        assertTrue(activity.isFullscreen);
    }

    @Test
    public void backChevronFinishesModernPresentation() {
        LoyaltyCardViewActivity activity = launch();
        View back = activity.findViewById(R.id.modern_back);
        assertTrue(back.isShown());
        assertEquals(context.getString(R.string.modern_back), back.getContentDescription());
        back.performClick();
        assertTrue(activity.isFinishing());
    }

    private int insert(String name, CatimaBarcode barcode) {
        return (int) DBHelper.insertLoyaltyCard(database, context, name, "", null, null,
                BigDecimal.ZERO, null, "123456789012", null, barcode, StandardCharsets.UTF_8,
                Color.BLUE, 0, null, 0);
    }

    private void saveImage(ImageLocationType type) throws Exception {
        Bitmap bitmap = Bitmap.createBitmap(100, 64, Bitmap.Config.ARGB_8888);
        bitmap.eraseColor(Color.BLUE);
        Utils.saveCardImage(context, bitmap, cardId, type);
    }

    private LoyaltyCardViewActivity launch() {
        Intent intent = new Intent(context, LoyaltyCardViewActivity.class)
                .putExtra(LoyaltyCardViewActivity.BUNDLE_ID, cardId)
                .putIntegerArrayListExtra(LoyaltyCardViewActivity.BUNDLE_CARDLIST,
                        new ArrayList<>(Arrays.asList(cardId, otherId)));
        controller = Robolectric.buildActivity(LoyaltyCardViewActivity.class, intent).setup().visible();
        LoyaltyCardViewActivity activity = controller.get();
        View decor = activity.getWindow().getDecorView();
        decor.measure(View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY));
        decor.layout(0, 0, 1080, 1920);
        return activity;
    }

    private void swipe(LoyaltyCardViewActivity activity, boolean next) {
        ImageView image = activity.findViewById(R.id.main_image);
        long time = SystemClock.uptimeMillis();
        float start = next ? 900 : 100;
        float end = next ? 100 : 900;
        MotionEvent down = MotionEvent.obtain(time, time, MotionEvent.ACTION_DOWN, start, 100, 0);
        MotionEvent up = MotionEvent.obtain(time, time + 100, MotionEvent.ACTION_UP, end, 100, 0);
        image.dispatchTouchEvent(down);
        image.dispatchTouchEvent(up);
        down.recycle();
        up.recycle();
    }
}
