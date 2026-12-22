package protect.card_locker.modern;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.widget.ImageView;

import androidx.core.graphics.ColorUtils;

import protect.card_locker.Utils;

/** Sample the number's region, accounting for fitted images and transparent pixels. */
final class ModernPhotoContrast {
    private ModernPhotoContrast() {}

    static int numberColor(Bitmap image, int[] background) {
        final float width = 85.6f;
        final float height = 53.98f;
        boolean crop = Utils.getRecommendedScaleTypeForThumbnailImage(image) == ImageView.ScaleType.CENTER_CROP;
        float sx = width / image.getWidth();
        float sy = height / image.getHeight();
        float scale = crop ? Math.max(sx, sy) : Math.min(sx, sy);
        float left = (width - image.getWidth() * scale) / 2;
        float top = (height - image.getHeight() * scale) / 2;
        double luminance = 0;
        // A small fixed sample avoids scanning or resizing full-resolution photos on bind.
        for (int row = 0; row < 4; row++) {
            for (int column = 0; column < 12; column++) {
                float x = width * (0.08f + (column + 0.5f) * 0.84f / 12);
                float y = height * (0.73f + (row + 0.5f) * 0.18f / 4);
                float fraction = (x / width + y / height) / 2;
                int base = fraction < 0.5f
                        ? ColorUtils.blendARGB(background[0], background[1], fraction * 2)
                        : ColorUtils.blendARGB(background[1], background[2], (fraction - 0.5f) * 2);
                float px = (x - left) / scale;
                float py = (y - top) / scale;
                if (px >= 0 && py >= 0 && px < image.getWidth() && py < image.getHeight()) {
                    base = ColorUtils.compositeColors(image.getPixel((int) px, (int) py), base);
                }
                luminance += ColorUtils.calculateLuminance(base);
            }
        }
        luminance /= 48;
        double blackContrast = (luminance + 0.05) / 0.05;
        double whiteContrast = 1.05 / (luminance + 0.05);
        return blackContrast >= whiteContrast ? Color.BLACK : Color.WHITE;
    }
}
