package protect.card_locker.modern;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;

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
        image.setBackground(ModernCardBackground.create(context, card));
        text.setText(card.store);
        text.setTextColor(ModernCardBackground.textColor(context));
    }
}
