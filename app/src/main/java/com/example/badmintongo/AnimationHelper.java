package com.example.badmintongo;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

public class AnimationHelper {

    /**
     * 1. Hiệu ứng nhấn lún xúc giác (96%) khi chạm giữ vào nút hoặc thẻ Card
     */
    @SuppressLint("ClickableViewAccessibility")
    public static void applyPressEffect(View... views) {
        for (View view : views) {
            if (view == null) continue;
            view.setOnTouchListener((v, event) -> {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        v.animate()
                                .scaleX(0.96f)
                                .scaleY(0.96f)
                                .setDuration(100)
                                .setInterpolator(new DecelerateInterpolator())
                                .start();
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        v.animate()
                                .scaleX(1.0f)
                                .scaleY(1.0f)
                                .setDuration(160)
                                .setInterpolator(new OvershootInterpolator(2.0f))
                                .start();
                        break;
                }
                return false;
            });
        }
    }

    /**
     * 2. Hiệu ứng các thẻ trượt nhẹ từ dưới lên tuần tự khi mở màn hình
     */
    public static void animateViewsEntrance(View... views) {
        for (int i = 0; i < views.length; i++) {
            View v = views[i];
            if (v == null) continue;
            v.setAlpha(0f);
            v.setTranslationY(40f);
            v.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(320)
                    .setStartDelay(i * 65L)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
        }
    }

    /**
     * 3. Hiệu ứng nảy nhẹ cho Icon Tab hoặc ô số OTP
     */
    public static void bounceView(View view) {
        if (view == null) return;
        view.setScaleX(0.85f);
        view.setScaleY(0.85f);
        view.animate()
                .scaleX(1.0f)
                .scaleY(1.0f)
                .setDuration(250)
                .setInterpolator(new OvershootInterpolator(2.5f))
                .start();
    }

    /**
     * 4. Phản hồi rung xúc giác nhẹ (Haptic Feedback) khi bấm phím
     */
    public static void vibrateLight(View view) {
        if (view != null) {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        }
    }

    /**
     * 5. Hiệu ứng lắc ngang (Shake) báo lỗi khi nhập thiếu OTP hoặc sai thông tin
     */
    public static void shakeError(View view) {
        if (view == null) return;
        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
        ObjectAnimator shake = ObjectAnimator.ofFloat(
                view, "translationX", 0f, -18f, 18f, -14f, 14f, -8f, 8f, 0f);
        shake.setDuration(420);
        shake.start();
    }

    /**
     * 6. Hiệu ứng nhảy nảy chữ khi cập nhật tổng tiền
     */
    public static void popTextUpdate(TextView textView, String newText) {
        if (textView == null) return;
        textView.setText(newText);
        textView.setScaleX(0.88f);
        textView.setScaleY(0.88f);
        textView.animate()
                .scaleX(1.0f)
                .scaleY(1.0f)
                .setDuration(220)
                .setInterpolator(new OvershootInterpolator(2.5f))
                .start();
    }

    /**
     * 7. Hiệu ứng nhịp thở (Pulse) cho đồng hồ đếm ngược giữ chỗ
     */
    public static void startPulseAnimation(View view) {
        if (view == null) return;
        ObjectAnimator alphaAnim = ObjectAnimator.ofFloat(view, "alpha", 1.0f, 0.35f);
        alphaAnim.setDuration(900);
        alphaAnim.setRepeatMode(ValueAnimator.REVERSE);
        alphaAnim.setRepeatCount(ValueAnimator.INFINITE);
        alphaAnim.start();
    }

    /**
     * 8. Hiệu ứng lơ lửng nhẹ nhàng cho icon 3D
     */
    public static void startFloatingAnimation(View view) {
        if (view == null) return;
        ObjectAnimator floatAnim = ObjectAnimator.ofFloat(view, "translationY", -10f, 10f);
        floatAnim.setDuration(1800);
        floatAnim.setRepeatMode(ValueAnimator.REVERSE);
        floatAnim.setRepeatCount(ValueAnimator.INFINITE);
        floatAnim.setInterpolator(new AccelerateDecelerateInterpolator());
        floatAnim.start();
    }

    /**
     * 9. Hiệu ứng tia laser quét lên xuống trên mã QR Check-in
     */
    public static void startQrScanAnimation(View scanLine, int heightDp) {
        if (scanLine == null) return;
        float scanDistance = heightDp * scanLine.getResources().getDisplayMetrics().density;
        ObjectAnimator scanAnim = ObjectAnimator.ofFloat(scanLine, "translationY", 0f, scanDistance);
        scanAnim.setDuration(1600);
        scanAnim.setRepeatMode(ValueAnimator.REVERSE);
        scanAnim.setRepeatCount(ValueAnimator.INFINITE);
        scanAnim.setInterpolator(new AccelerateDecelerateInterpolator());
        scanAnim.start();
    }
}