package protect.card_locker.modern;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;

import androidx.core.graphics.ColorUtils;

import java.util.Random;

import protect.card_locker.LoyaltyCard;
import protect.card_locker.Utils;

/** Lightweight, repeatable pastel artwork. No bitmaps, files or network required. */
public final class ModernCardBackground {
    public static final int TEXT_COLOR = Color.rgb(48, 43, 53);

    private ModernCardBackground() {}

    public static int[] colors(LoyaltyCard card) {
        return colors(card, false);
    }

    public static int[] colors(LoyaltyCard card, boolean dark) {
        // Use the persisted ID so editing the name, number or header color never reshuffles it.
        Random random = new Random(card.id * 0x9E3779B97F4A7C15L);
        float hue = random.nextFloat() * 360f;
        float saturation = (dark ? 0.22f : 0.32f) + random.nextFloat() * (dark ? 0.10f : 0.16f);
        float lightness = (dark ? 0.27f : 0.84f) + random.nextFloat() * 0.04f;
        int[] colors = new int[]{
                ColorUtils.HSLToColor(new float[]{hue, saturation, lightness + 0.07f}),
                ColorUtils.HSLToColor(new float[]{(hue + 6f) % 360f, saturation, lightness}),
                ColorUtils.HSLToColor(new float[]{(hue + 12f) % 360f, saturation, lightness - 0.06f})
        };
        for (int i = 0; i < colors.length; i++) {
            while (ColorUtils.calculateContrast(textColor(dark), colors[i]) < (dark ? 4.5 : 7)) {
                colors[i] = ColorUtils.setAlphaComponent(
                        ColorUtils.blendARGB(colors[i], dark ? Color.BLACK : Color.WHITE, 0.04f), 255);
            }
        }
        return colors;
    }

    public static int textColor(Context context) {
        return textColor(Utils.isDarkModeEnabled(context));
    }

    public static int textColor(boolean dark) {
        return dark ? Color.rgb(247, 244, 250) : TEXT_COLOR;
    }

    public static GradientDrawable create(Context context, LoyaltyCard card) {
        boolean dark = Utils.isDarkModeEnabled(context);
        GradientDrawable background = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, colors(card, dark));
        int stroke = Math.max(1, Math.round(context.getResources().getDisplayMetrics().density));
        background.setStroke(stroke, dark ? 0x24FFFFFF : 0x80FFFFFF);
        return background;
    }
}
