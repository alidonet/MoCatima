package protect.card_locker;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static org.hamcrest.Matchers.allOf;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.View;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.uiautomator.UiDevice;

import com.google.zxing.BarcodeFormat;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.io.File;

import protect.card_locker.modern.ModernDisplaySettings;
import protect.card_locker.preferences.Settings;

@RunWith(AndroidJUnit4.class)
public class ModernListTest {
    private final Context context = ApplicationProvider.getApplicationContext();
    private DBHelper helper;
    private int cardId;
    private SharedPreferences details;
    private boolean previousShowCardId;

    @Before
    public void seedCard() {
        ModernDisplaySettings.setEnabled(context, false);
        details = context.getSharedPreferences(context.getString(R.string.sharedpreference_card_details), Context.MODE_PRIVATE);
        previousShowCardId = details.getBoolean(context.getString(R.string.sharedpreference_card_details_show_card_id), false);
        details.edit().putBoolean(context.getString(R.string.sharedpreference_card_details_show_card_id), false).commit();
        helper = new DBHelper(context);
        cardId = (int) DBHelper.insertLoyaltyCard(helper.getWritableDatabase(), context,
                "Modern Test Store", "Test note", null, null, BigDecimal.ZERO, null,
                "123456789012", null, CatimaBarcode.fromBarcode(BarcodeFormat.CODE_128),
                StandardCharsets.ISO_8859_1, Color.rgb(25, 100, 160), 1, null, 0);
        assertTrue(cardId > 0);
    }

    @After
    public void cleanUp() {
        ModernDisplaySettings.setEnabled(context, false);
        details.edit().putBoolean(context.getString(R.string.sharedpreference_card_details_show_card_id), previousShowCardId).commit();
        DBHelper.deleteLoyaltyCard(helper.getWritableDatabase(), context, cardId);
        helper.close();
    }

    @Test
    public void switchLayoutRetainsSelectionAndSurvivesRecreation() {
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            assertFalse(ModernDisplaySettings.isEnabled(context));
            scenario.onActivity(activity -> {
                RecyclerView list = activity.findViewById(R.id.list);
                LoyaltyCardCursorAdapter adapter = (LoyaltyCardCursorAdapter) list.getAdapter();
                adapter.toggleSelection(0);
                adapter.showDisplayOptionsDialog();
            });
            onView(withText(R.string.show_card_id)).perform(click());
            onView(withText(R.string.modern_display_mode)).perform(click());
            onView(withText(R.string.modern_list)).perform(click());
            onView(allOf(withId(R.id.store), withText("Modern Test Store"))).check(matches(isDisplayed()));
            onView(withText("123456789012")).check(matches(isDisplayed()));
            scenario.onActivity(activity -> {
                RecyclerView list = activity.findViewById(R.id.list);
                LoyaltyCardCursorAdapter adapter = (LoyaltyCardCursorAdapter) list.getAdapter();
                assertEquals(1, ((GridLayoutManager) list.getLayoutManager()).getSpanCount());
                assertEquals(1, adapter.getSelectedItemCount());
                assertEquals(cardId, adapter.getSelectedItems().get(0).id);
                assertEquals(1, adapter.getItemViewType(0));
                assertEquals(View.VISIBLE, list.findViewHolderForAdapterPosition(0)
                        .itemView.findViewById(R.id.selected_thumbnail).getVisibility());
            });
            scenario.recreate();
            assertTrue(ModernDisplaySettings.isEnabled(context));
            scenario.onActivity(activity -> {
                RecyclerView list = activity.findViewById(R.id.list);
                assertEquals(1, ((GridLayoutManager) list.getLayoutManager()).getSpanCount());
                ((LoyaltyCardCursorAdapter) list.getAdapter()).showDisplayOptionsDialog();
            });
            onView(withText(R.string.modern_display_mode)).perform(click());
            onView(withText(R.string.modern_classic)).perform(click());
            scenario.onActivity(activity -> {
                RecyclerView list = activity.findViewById(R.id.list);
                assertEquals(new Settings(activity).getPreferredColumnCount(),
                        ((GridLayoutManager) list.getLayoutManager()).getSpanCount());
                assertEquals(0, list.getAdapter().getItemViewType(0));
            });
        }
    }

    @Test
    public void modernSearchAndCardPresentationUseExistingFlow() {
        ModernDisplaySettings.setEnabled(context, true);
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            onView(withId(R.id.action_search)).perform(click());
            onView(withId(androidx.appcompat.R.id.search_src_text))
                    .perform(replaceText("NoSuchModernCard"), closeSoftKeyboard());
            onView(withId(R.id.noMatchingCardsText)).check(matches(isDisplayed()));
            onView(withId(androidx.appcompat.R.id.search_src_text))
                    .perform(replaceText("Modern"), closeSoftKeyboard());
            onView(allOf(withId(R.id.store), withText("Modern Test Store"))).check(matches(isDisplayed()));
            assertTrue(UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
                    .takeScreenshot(new File(context.getExternalFilesDir(null), "modern-list.png")));
            onView(withId(R.id.store)).perform(click());
            onView(withId(R.id.main_card_view)).check(matches(isDisplayed()));
            UiDevice.getInstance(InstrumentationRegistry.getInstrumentation()).pressBack();
            onView(allOf(withId(R.id.store), withText("Modern Test Store"))).check(matches(isDisplayed()));
        }
    }

    @Test
    public void gridPersistsAndSwitchesBackToListAndClassic() {
        details.edit().putBoolean(context.getString(R.string.sharedpreference_card_details_show_card_id), true).commit();
        try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
            chooseMode(scenario, R.string.modern_grid);
            onView(allOf(withId(R.id.store), withText("Modern Test Store"))).check(matches(isDisplayed()));
            scenario.onActivity(activity -> {
                RecyclerView list = activity.findViewById(R.id.list);
                assertEquals(2, ((GridLayoutManager) list.getLayoutManager()).getSpanCount());
                assertEquals(ModernDisplaySettings.GRID, list.getAdapter().getItemViewType(0));
                View card = list.findViewHolderForAdapterPosition(0).itemView;
                assertTrue(card.getHeight() > 0);
                assertTrue(card.getHeight() < card.getWidth() * 0.75f);
                assertTrue(card.findViewById(R.id.cardId).getY()
                        > card.findViewById(R.id.store).getY() + card.findViewById(R.id.store).getHeight());
                assertTrue(card.findViewById(R.id.star).getWidth()
                        <= 24 * activity.getResources().getDisplayMetrics().density);
            });
            scenario.recreate();
            assertEquals(ModernDisplaySettings.GRID, ModernDisplaySettings.getMode(context));
            onView(allOf(withId(R.id.store), withText("Modern Test Store"))).perform(click());
            onView(withId(R.id.main_card_view)).check(matches(isDisplayed()));
            UiDevice.getInstance(InstrumentationRegistry.getInstrumentation()).pressBack();
            chooseMode(scenario, R.string.modern_list);
            scenario.onActivity(activity -> {
                RecyclerView list = activity.findViewById(R.id.list);
                assertEquals(1, ((GridLayoutManager) list.getLayoutManager()).getSpanCount());
                assertEquals(ModernDisplaySettings.LIST, list.getAdapter().getItemViewType(0));
            });
            chooseMode(scenario, R.string.modern_classic);
            scenario.onActivity(activity -> {
                RecyclerView list = activity.findViewById(R.id.list);
                assertEquals(new Settings(activity).getPreferredColumnCount(),
                        ((GridLayoutManager) list.getLayoutManager()).getSpanCount());
                assertEquals(ModernDisplaySettings.CLASSIC, list.getAdapter().getItemViewType(0));
            });
        }
    }

    private void chooseMode(ActivityScenario<MainActivity> scenario, int label) {
        scenario.onActivity(activity -> {
            RecyclerView list = activity.findViewById(R.id.list);
            ((LoyaltyCardCursorAdapter) list.getAdapter()).showDisplayOptionsDialog();
        });
        onView(withText(R.string.modern_display_mode)).perform(click());
        onView(withText(label)).perform(click());
    }
}
