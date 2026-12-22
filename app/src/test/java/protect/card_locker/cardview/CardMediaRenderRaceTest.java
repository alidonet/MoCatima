package protect.card_locker.cardview;

import static org.junit.Assert.assertSame;
import static org.robolectric.Shadows.shadowOf;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.os.Looper;
import android.widget.ImageView;
import android.widget.TextView;

import com.google.android.material.card.MaterialCardView;
import com.google.zxing.BarcodeFormat;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.LooperMode;
import org.robolectric.util.ReflectionHelpers;

import java.nio.charset.StandardCharsets;
import java.util.LinkedList;
import java.util.Map;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import protect.card_locker.CatimaBarcode;
import protect.card_locker.MainActivity;
import protect.card_locker.async.TaskHandler;

@RunWith(RobolectricTestRunner.class)
@LooperMode(LooperMode.Mode.PAUSED)
public class CardMediaRenderRaceTest {
    @Test
    public void pendingBarcodeCannotOverwritePhotoSelectedAfterIt() throws Exception {
        ActivityController<MainActivity> activity = Robolectric.buildActivity(MainActivity.class).setup();
        ImageView image = new ImageView(activity.get());
        image.layout(0, 0, 320, 320);
        TextView description = new TextView(activity.get());
        MaterialCardView card = new MaterialCardView(activity.get());
        LoyaltyCardMainImageRenderer renderer = new LoyaltyCardMainImageRenderer(activity.get(), success -> {});
        Bitmap photo = Bitmap.createBitmap(100, 64, Bitmap.Config.ARGB_8888);
        photo.eraseColor(Color.BLUE);
        try {
            renderer.renderCurrent(LoyaltyCardImageType.BARCODE, null, null,
                    CatimaBarcode.fromBarcode(BarcodeFormat.QR_CODE), StandardCharsets.UTF_8,
                    "123456", null, image, description, card, false, false);
            TaskHandler tasks = ReflectionHelpers.getField(renderer, "tasks");
            Map<TaskHandler.TYPE, LinkedList<Future<?>>> queue = ReflectionHelpers.getField(tasks, "taskList");
            Future<?> barcode = queue.get(TaskHandler.TYPE.BARCODE).getFirst();
            renderer.renderCurrent(LoyaltyCardImageType.IMAGE_FRONT, photo, null, null,
                    StandardCharsets.UTF_8, "123456", null, image, description, card, false, false);
            // Wait for encoding, then deliver its queued UI callback after the photo was selected.
            barcode.get(5, TimeUnit.SECONDS);
            shadowOf(Looper.getMainLooper()).idle();
            assertSame(photo, ((BitmapDrawable) image.getDrawable()).getBitmap());
        } finally {
            renderer.cancelPending();
            activity.pause().stop().destroy();
        }
    }
}
