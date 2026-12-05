package com.example.badmintongo;

import android.app.Activity;
import android.graphics.Color;
import android.view.View;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class SystemBarHelper {

    /**
     * Dành cho màn hình có Header trên cùng và Thanh nút cố định dưới đáy
     */
    public static void setupEdgeToEdgeWithBottomBar(Activity activity, View topView, View bottomView) {
        setupWindow(activity);

        View rootView = activity.findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );

            // Đẩy Header xuống dưới tai thỏ / camera nốt ruồi
            if (topView != null) {
                int originalTopPadding = dpToPx(activity, 16);
                topView.setPadding(
                        topView.getPaddingLeft(),
                        insets.top + originalTopPadding,
                        topView.getPaddingRight(),
                        topView.getPaddingBottom()
                );
            }

            // Đẩy thanh nút bấm lên trên 3 nút ảo (Samsung/Xiaomi) hoặc vạch cử chỉ
            if (bottomView != null) {
                int originalBottomPadding = dpToPx(activity, 12);
                bottomView.setPadding(
                        bottomView.getPaddingLeft(),
                        bottomView.getPaddingTop(),
                        bottomView.getPaddingRight(),
                        insets.bottom + originalBottomPadding
                );
            }

            return windowInsets;
        });
    }

    /**
     * Dành cho màn hình cuộn toàn trang (NestedScrollView)
     */
    public static void setupEdgeToEdgeScrollable(Activity activity, View rootView) {
        setupWindow(activity);

        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );

            rootView.setPadding(
                    insets.left,
                    insets.top,
                    insets.right,
                    insets.bottom
            );

            return windowInsets;
        });
    }

    private static void setupWindow(Activity activity) {
        // Cho phép tràn viền
        WindowCompat.setDecorFitsSystemWindows(activity.getWindow(), false);

        // Đảm bảo icon pin, sóng, giờ luôn màu trắng (chuẩn Dark Mode)
        WindowInsetsControllerCompat controller =
                new WindowInsetsControllerCompat(activity.getWindow(), activity.getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(false);
        controller.setAppearanceLightNavigationBars(false);

        // Trong suốt thanh hệ thống
        activity.getWindow().setStatusBarColor(Color.TRANSPARENT);
        activity.getWindow().setNavigationBarColor(Color.TRANSPARENT);
    }

    public static int dpToPx(Activity activity, int dp) {
        return (int) (dp * activity.getResources().getDisplayMetrics().density);
    }
}