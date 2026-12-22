package protect.card_locker.modern;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import protect.card_locker.shared.ForegroundColorHelper;
import protect.card_locker.LoyaltyCard;
import protect.card_locker.Utils;

public final class ModernCardThumbnail {
    private ModernCardThumbnail() {}

    public static void bind(Context context, LoyaltyCard card, Bitmap icon,
                            ImageView image, TextView text) {
        int color = Utils.getHeaderColor(context, card);
        image.setImageBitmap(icon);
        text.setVisibility(icon == null ? View.VISIBLE : View.GONE);
        if (icon != null) {
            image.setBackgroundColor(ForegroundColorHelper.Companion.needsDarkForeground(color)
                    ? Color.BLACK : Color.WHITE);
            image.setScaleType(Utils.getRecommendedScaleTypeForThumbnailImage(icon));
            return;
        }
        GradientDrawable background = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{androidx.core.graphics.ColorUtils.blendARGB(color, Color.WHITE, 0.12f), color});
        image.setBackground(background);
        text.setText(card.store);
        text.setTextColor(ForegroundColorHelper.Companion.needsDarkForeground(color)
                ? Color.BLACK : Color.WHITE);
    }
}
