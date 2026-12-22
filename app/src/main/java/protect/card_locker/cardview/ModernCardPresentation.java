package protect.card_locker.cardview;

import android.content.pm.ActivityInfo;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewConfiguration;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.view.ViewCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat;

import com.google.android.material.card.MaterialCardView;
import com.google.zxing.BarcodeFormat;

import protect.card_locker.LoyaltyCard;
import protect.card_locker.R;
import protect.card_locker.Utils;
import protect.card_locker.databinding.LoyaltyCardViewLayoutBinding;
import protect.card_locker.databinding.ModernCardPresentationLayoutBinding;
import protect.card_locker.modern.ModernCardBackground;

/** Modern presentation reuses the original activity's media, editor and window preferences. */
final class ModernCardPresentation {
    private final LoyaltyCardViewActivity activity;
    private final ModernCardPresentationLayoutBinding binding;
    private final MaterialCardView card;
    private final ImageView image;
    private final TextView description;
    private final Runnable next;
    private final Runnable previous;
    private float downX;
    private float downY;

    ModernCardPresentation(LoyaltyCardViewActivity activity, LoyaltyCardViewLayoutBinding legacy,
                           Runnable next, Runnable previous) {
        this.activity = activity;
        this.next = next;
        this.previous = previous;
        card = legacy.mainCardView;
        image = legacy.mainImage;
        description = legacy.mainImageDescription;
        activity.setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        if (activity.getSupportActionBar() != null) {
            activity.getSupportActionBar().hide();
        }
        ViewGroup root = legacy.getRoot();
        for (int i = 0; i < root.getChildCount(); i++) {
            root.getChildAt(i).setVisibility(View.GONE);
        }
        ((ViewGroup) card.getParent()).removeView(card);
        binding = ModernCardPresentationLayoutBinding.inflate(activity.getLayoutInflater(), root, false);
        root.addView(binding.getRoot());
        ConstraintLayout.LayoutParams layout = new ConstraintLayout.LayoutParams(0, 0);
        layout.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
        layout.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;
        layout.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
        layout.bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID;
        binding.modernMedia.addView(card, layout);
        ViewCompat.setAccessibilityHeading(binding.modernCardTitle, true);
        card.setRadius(dp(20));
        card.setCardElevation(0);
        card.setStrokeWidth(0);
        card.setContentPadding(dp(12), dp(12), dp(12), dp(12));
        image.setScaleType(ImageView.ScaleType.FIT_CENTER);
        image.setOnClickListener(null);
        image.setOnLongClickListener(null);
        description.setTextSize(14);
        description.setTypeface(Typeface.MONOSPACE);
        description.setLetterSpacing(0.03f);
        Drawable back = binding.modernBack.getDrawable().mutate();
        back.setAutoMirrored(true);
        binding.modernBack.setImageDrawable(back);
        binding.modernBack.setOnClickListener(view -> activity.getOnBackPressedDispatcher().onBackPressed());
        binding.modernEdit.setOnClickListener(view -> legacy.fabEdit.performClick());
        binding.modernMedia.setOnTouchListener(this::onTouch);
        card.setOnTouchListener(this::onTouch);
        image.setOnTouchListener(this::onTouch);
        description.setOnTouchListener(this::onTouch);
    }

    View getRoot() {
        return binding.getRoot();
    }

    View getEditButton() {
        return binding.modernEdit;
    }

    void bind(LoyaltyCard loyaltyCard) {
        binding.modernHeader.setBackground(ModernCardBackground.create(activity, loyaltyCard));
        binding.modernCardTitle.setText(loyaltyCard.store);
        binding.modernCardTitle.setTextColor(ModernCardBackground.textColor(activity));
        binding.modernBack.setImageTintList(ColorStateList.valueOf(ModernCardBackground.textColor(activity)));
        Utils.setNavigationBarColor(activity, null, Utils.resolveBackgroundColor(activity),
                !Utils.isDarkModeEnabled(activity));
    }

    void showThumbnail(Bitmap thumbnail) {
        image.setImageBitmap(thumbnail);
        image.setBackgroundColor(Color.TRANSPARENT);
        image.setVisibility(View.VISIBLE);
        image.setContentDescription(activity.getString(R.string.thumbnailDescription));
        card.setCardBackgroundColor(Color.TRANSPARENT);
    }

    void updateMedia(LoyaltyCardImageType type, protect.card_locker.CatimaBarcode format) {
        boolean barcode = type == LoyaltyCardImageType.BARCODE;
        description.setVisibility(barcode || type == LoyaltyCardImageType.NONE ? View.VISIBLE : View.GONE);
        ConstraintLayout.LayoutParams layout = (ConstraintLayout.LayoutParams) card.getLayoutParams();
        layout.height = type == LoyaltyCardImageType.NONE ? ViewGroup.LayoutParams.WRAP_CONTENT : 0;
        layout.dimensionRatio = type == LoyaltyCardImageType.NONE ? null : "1:1";
        if (barcode && format != null && !format.isSquare() && format.format() != BarcodeFormat.DATA_MATRIX) {
            layout.dimensionRatio = "2:1";
        } else if (!barcode && type != LoyaltyCardImageType.NONE) {
            Drawable drawable = image.getDrawable();
            if (drawable != null && drawable.getIntrinsicWidth() > 0 && drawable.getIntrinsicHeight() > 0) {
                layout.dimensionRatio = drawable.getIntrinsicWidth() + ":" + drawable.getIntrinsicHeight();
            }
        }
        card.setLayoutParams(layout);
    }

    void updateNavigation(boolean canGoPrevious, boolean canGoNext) {
        ViewCompat.removeAccessibilityAction(image, AccessibilityNodeInfoCompat.ACTION_CLICK);
        ViewCompat.removeAccessibilityAction(image, AccessibilityNodeInfoCompat.ACTION_LONG_CLICK);
        ViewCompat.removeAccessibilityAction(image, AccessibilityNodeInfoCompat.ACTION_SCROLL_FORWARD);
        ViewCompat.removeAccessibilityAction(image, AccessibilityNodeInfoCompat.ACTION_SCROLL_BACKWARD);
        if (canGoNext) {
            ViewCompat.replaceAccessibilityAction(image,
                    AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_SCROLL_FORWARD,
                    activity.getString(R.string.modern_next_media), (view, arguments) -> {
                        next.run();
                        return true;
                    });
        }
        if (canGoPrevious) {
            ViewCompat.replaceAccessibilityAction(image,
                    AccessibilityNodeInfoCompat.AccessibilityActionCompat.ACTION_SCROLL_BACKWARD,
                    activity.getString(R.string.modern_previous_media), (view, arguments) -> {
                        previous.run();
                        return true;
                    });
        }
    }

    private boolean onTouch(View view, MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = event.getRawX();
                downY = event.getRawY();
                return true;
            case MotionEvent.ACTION_UP:
                float dx = event.getRawX() - downX;
                float dy = event.getRawY() - downY;
                if (Math.abs(dx) >= dp(48) && Math.abs(dx) > Math.abs(dy)) {
                    boolean rtl = activity.getResources().getConfiguration().getLayoutDirection()
                            == View.LAYOUT_DIRECTION_RTL;
                    if ((dx < 0) != rtl) {
                        next.run();
                    } else {
                        previous.run();
                    }
                } else if (Math.max(Math.abs(dx), Math.abs(dy))
                        <= ViewConfiguration.get(activity).getScaledTouchSlop()) {
                    view.performClick();
                }
                return true;
            default:
                return true;
        }
    }

    private int dp(int value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }
}
