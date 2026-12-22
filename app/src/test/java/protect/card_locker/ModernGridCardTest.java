package protect.card_locker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.ImageView;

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

    @Test
    public void showsStoredThumbnailAndClearsItWhenHolderIsReused() {
        Activity activity = Robolectric.setupActivity(MainActivity.class);
        View root = LayoutInflater.from(activity).inflate(R.layout.modern_grid_card, null, false);
        LoyaltyCard card = new LoyaltyCard();
        card.store = "Photo Card";
        card.cardId = "123456";
        card.headerColor = Color.WHITE;
        Bitmap bitmap = Bitmap.createBitmap(80, 50, Bitmap.Config.ARGB_8888);
        bitmap.eraseColor(Color.RED);
        card.setImageThumbnail(bitmap, null);

        ModernGridCard.bind(activity, card, root, true);
        ImageView photo = root.findViewById(R.id.modern_card_photo);
        assertEquals(View.VISIBLE, photo.getVisibility());
        assertNotNull(photo.getDrawable());
        assertEquals(View.VISIBLE, root.findViewById(R.id.modern_photo_shade).getVisibility());
        assertEquals(Color.WHITE, ((TextView) root.findViewById(R.id.store)).getCurrentTextColor());

        card.setImageThumbnail(null, null);
        ModernGridCard.bind(activity, card, root, true);
        assertEquals(View.GONE, photo.getVisibility());
        assertTrue(photo.getDrawable() == null
                || ((BitmapDrawable) photo.getDrawable()).getBitmap() == null);
        assertEquals(View.GONE, root.findViewById(R.id.modern_photo_shade).getVisibility());
        assertEquals(protect.card_locker.modern.ModernCardBackground.TEXT_COLOR, ((TextView) root.findViewById(R.id.store)).getCurrentTextColor());
    }
    @Test
    public void titlePlacementFollowsPhotoAndNameBelowOptionWhenRebinding() {
        Activity activity = Robolectric.setupActivity(MainActivity.class);
        View root = LayoutInflater.from(activity).inflate(R.layout.modern_grid_card, null, false);
        LoyaltyCard card = new LoyaltyCard();
        card.store = "A very long card name that must fit on one line below its card";
        card.cardId = "123456";
        TextView inside = root.findViewById(R.id.store);
        TextView below = root.findViewById(R.id.modern_card_name_below);

        ModernGridCard.bind(activity, card, root, true, false);
        assertEquals(View.VISIBLE, inside.getVisibility());
        assertEquals(View.GONE, below.getVisibility());
        Bitmap bitmap = Bitmap.createBitmap(80, 50, Bitmap.Config.ARGB_8888);
        bitmap.eraseColor(Color.BLUE);
        card.setImageThumbnail(bitmap, null);
        ModernGridCard.bind(activity, card, root, true, false);
        assertEquals(View.GONE, inside.getVisibility());
        assertEquals(View.GONE, below.getVisibility());
        assertEquals(card.store, root.getContentDescription());

        ModernGridCard.bind(activity, card, root, true, true);
        assertEquals(View.GONE, inside.getVisibility());
        assertEquals(View.VISIBLE, below.getVisibility());
        assertEquals(card.store, below.getText().toString());
        assertEquals(1, below.getMaxLines());
        assertEquals(android.text.TextUtils.TruncateAt.END, below.getEllipsize());
        card.setImageThumbnail(null, null);
        ModernGridCard.bind(activity, card, root, true, true);
        assertEquals(View.GONE, inside.getVisibility());
        assertEquals(View.VISIBLE, below.getVisibility());
        ModernGridCard.bind(activity, card, root, true, false);
        assertEquals(View.VISIBLE, inside.getVisibility());
        assertEquals(View.GONE, below.getVisibility());
    }

}
