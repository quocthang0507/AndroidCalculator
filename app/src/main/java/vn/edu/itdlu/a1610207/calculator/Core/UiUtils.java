package vn.edu.itdlu.a1610207.calculator.Core;

import android.app.Activity;
import android.view.View;
import android.view.Window;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

/**
 * UI helpers for edge-to-edge system bar insets and light status/navigation bar appearance.
 */
public final class UiUtils {
    private UiUtils() {
    }

    /**
     * Applies system bar + display cutout insets as padding on {@code targetView} and ensures
     * dark status/navigation bar icons on light backgrounds (Android 15/16 edge-to-edge safe).
     */
    public static void applySystemBarInsets(Activity activity, View targetView) {
        Window window = activity.getWindow();
        if (window != null) {
            WindowInsetsControllerCompat controller =
                    new WindowInsetsControllerCompat(window, window.getDecorView());
            controller.setAppearanceLightStatusBars(true);
            controller.setAppearanceLightNavigationBars(true);
        }

        if (targetView == null) {
            return;
        }
        final int initialLeft = targetView.getPaddingLeft();
        final int initialTop = targetView.getPaddingTop();
        final int initialRight = targetView.getPaddingRight();
        final int initialBottom = targetView.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(targetView, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );
            v.setPadding(
                    initialLeft + insets.left,
                    initialTop + insets.top,
                    initialRight + insets.right,
                    initialBottom + insets.bottom
            );
            return WindowInsetsCompat.CONSUMED;
        });
        ViewCompat.requestApplyInsets(targetView);
    }
}
