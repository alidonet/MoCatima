package protect.card_locker;

import static org.junit.Assert.*;
import android.graphics.Color;
import androidx.core.graphics.ColorUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import protect.card_locker.modern.ModernCardBackground;

@RunWith(RobolectricTestRunner.class)
public class ModernCardBackgroundTest {
    @Test
    public void darkPaletteHasReadableTextAcrossAllStops() {
        LoyaltyCard card = new LoyaltyCard();
        for (int id = 1; id <= 1000; id++) {
            card.id = id;
            for (int color : ModernCardBackground.colors(card, true)) {
                assertEquals(255, Color.alpha(color));
                assertTrue(ColorUtils.calculateContrast(ModernCardBackground.textColor(true), color) >= 4.5);
            }
        }
    }

    @Test
    public void paletteIsStableAcrossEditsAndVariesAcrossCards() {
        LoyaltyCard card = new LoyaltyCard();
        card.id = 42;
        int[] original = ModernCardBackground.colors(card);
        card.store = "Renamed";
        card.cardId = "Changed";
        card.headerColor = Color.RED;
        assertArrayEquals(original, ModernCardBackground.colors(card));
        card.id = 43;
        assertFalse(java.util.Arrays.equals(original, ModernCardBackground.colors(card)));
    }

    @Test
    public void generatedPastelsStayOpaqueSoftAndReadable() {
        LoyaltyCard card = new LoyaltyCard();
        for (int id = 1; id <= 1000; id++) {
            card.id = id;
            for (int color : ModernCardBackground.colors(card)) {
                float[] hsl = new float[3];
                ColorUtils.colorToHSL(color, hsl);
                assertEquals(255, Color.alpha(color));
                assertTrue(hsl[1] >= 0.29f && hsl[1] <= 0.51f);
                assertTrue(hsl[2] >= 0.77f && hsl[2] <= 0.96f);
                assertTrue(ColorUtils.calculateContrast(ModernCardBackground.TEXT_COLOR, color) >= 7);
            }
        }
    }
}
