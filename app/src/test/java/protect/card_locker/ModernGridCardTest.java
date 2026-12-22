package protect.card_locker;

import static org.junit.Assert.assertEquals;

import android.app.Activity;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;

import protect.card_locker.modern.ModernGridCard;

@RunWith(RobolectricTestRunner.class)
public class ModernGridCardTest {
    @Test
    public void rebindsNumberVisibilityAndAcceptsTransparentStoredColor() {
        Activity activity = Robolectric.setupActivity(MainActivity.class);
        View root = LayoutInflater.from(activity).inflate(R.layout.modern_grid_card, null, false);
        LoyaltyCard card = new LoyaltyCard();
        card.store = "Grid Test";
        card.cardId = "0123456789";
        card.headerColor = Color.TRANSPARENT;

        ModernGridCard.bind(activity, card, root, true);
        TextView number = root.findViewById(R.id.cardId);
        assertEquals("0123456789", number.getText().toString());
        assertEquals(View.VISIBLE, number.getVisibility());

        ModernGridCard.bind(activity, card, root, false);
        assertEquals(View.GONE, number.getVisibility());
        card.store = "Another Card";
        card.cardId = "";
        ModernGridCard.bind(activity, card, root, true);
        assertEquals("Another Card", ((TextView) root.findViewById(R.id.store)).getText().toString());
        assertEquals(View.GONE, number.getVisibility());
    }
}
