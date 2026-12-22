package protect.card_locker.modern;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.graphics.ColorUtils;

import protect.card_locker.LoyaltyCard;
import protect.card_locker.R;
import protect.card_locker.Utils;

public final class ModernGridCard {
    private ModernGridCard() {}

    public static void bind(Context context, LoyaltyCard card, View root, boolean showNumber) {
        bind(context, card, root, showNumber, false);
    }

    public static void bind(Context context, LoyaltyCard card, View root, boolean showNumber, boolean showNameBelow) {
        root.findViewById(R.id.modern_card_background).setBackground(ModernCardBackground.create(context, card));
        Bitmap image = card.getImageThumbnail(context);
        ImageView photo = root.findViewById(R.id.modern_card_photo);
        View shade = root.findViewById(R.id.modern_photo_shade);
        photo.setImageBitmap(image);
        photo.setScaleType(Utils.getRecommendedScaleTypeForThumbnailImage(image));
        photo.setVisibility(image != null ? View.VISIBLE : View.GONE);
        int numberColor = image == null ? ModernCardBackground.textColor(context)
                : ModernPhotoContrast.numberColor(image, ModernCardBackground.colors(card, Utils.isDarkModeEnabled(context)));
        shade.setVisibility(image != null && numberColor == Color.WHITE && showNumber
                && !card.cardId.isEmpty() ? View.VISIBLE : View.GONE);
        shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{Color.TRANSPARENT, Color.TRANSPARENT, 0x48000000}));
        int foreground = image != null ? Color.WHITE : ModernCardBackground.textColor(context);
        TextView title = root.findViewById(R.id.store);
        TextView number = root.findViewById(R.id.cardId);
        title.setText(card.store);
        title.setTextColor(foreground);
        title.setVisibility(!showNameBelow && image == null ? View.VISIBLE : View.GONE);
        TextView below = root.findViewById(R.id.modern_card_name_below);
        below.setText(card.store);
        below.setTextColor(ModernCardBackground.textColor(context));
        below.setVisibility(showNameBelow ? View.VISIBLE : View.GONE);
        root.setContentDescription(!showNameBelow && image != null ? card.store : null);
        number.setText(card.cardId);
        number.setTextColor(image != null ? numberColor : ColorUtils.setAlphaComponent(numberColor, 210));
        number.setVisibility(showNumber && !card.cardId.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
