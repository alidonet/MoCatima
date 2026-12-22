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
        int color = ColorUtils.setAlphaComponent(Utils.getHeaderColor(context, card), 255);
        GradientDrawable background = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{ColorUtils.blendARGB(color, Color.WHITE, 0.10f), color,
                        ColorUtils.blendARGB(color, Color.BLACK, 0.10f)});
        root.findViewById(R.id.modern_card_background).setBackground(background);
        Bitmap image = card.getImageThumbnail(context);
        ImageView photo = root.findViewById(R.id.modern_card_photo);
        View shade = root.findViewById(R.id.modern_photo_shade);
        photo.setImageBitmap(image);
        photo.setScaleType(Utils.getRecommendedScaleTypeForThumbnailImage(image));
        photo.setVisibility(image != null ? View.VISIBLE : View.GONE);
        shade.setVisibility(image != null ? View.VISIBLE : View.GONE);
        shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xAA000000, 0x22000000, 0xBB000000}));
        int foreground = image != null || ColorUtils.calculateContrast(Color.WHITE, color)
                >= ColorUtils.calculateContrast(Color.BLACK, color) ? Color.WHITE : Color.BLACK;
        TextView title = root.findViewById(R.id.store);
        TextView number = root.findViewById(R.id.cardId);
        title.setText(card.store);
        title.setTextColor(foreground);
        number.setText(card.cardId);
        number.setTextColor(ColorUtils.setAlphaComponent(foreground, 210));
        number.setVisibility(showNumber && !card.cardId.isEmpty() ? View.VISIBLE : View.GONE);
    }
}
