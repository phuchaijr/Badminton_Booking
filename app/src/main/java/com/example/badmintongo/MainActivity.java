package com.example.badmintongo;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.fragment.app.Fragment;
import com.example.badmintongo.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private final int COLOR_ACTIVE = Color.parseColor("#CCFF00");
    private final int COLOR_INACTIVE = Color.parseColor("#828A7F");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat controller =
                new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(false);
        controller.setAppearanceLightNavigationBars(false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
            );

            binding.fragmentContainer.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    0
            );

            binding.bottomNavContainer.setPadding(
                    0,
                    dpToPx(8),
                    0,
                    systemBars.bottom + dpToPx(4)
            );

            return windowInsets;
        });

        AnimationHelper.applyPressEffect(binding.btnQuickAction);

        selectTab(0, new HomeFragment());

        binding.navHome.setOnClickListener(v -> selectTab(0, new HomeFragment()));
        binding.navSchedule.setOnClickListener(v -> selectTab(1, new MyScheduleFragment()));
        binding.navMatchmaking.setOnClickListener(v -> selectTab(2, new MatchmakingFragment()));
        binding.navProfile.setOnClickListener(v -> selectTab(3, new ProfileFragment()));

        binding.btnQuickAction.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, BookingActivity.class);
            startActivity(intent);
        });
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    public void selectTab(int index, Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out)
                .replace(R.id.fragmentContainer, fragment)
                .commit();

        updateTabState(binding.navHome, index == 0);
        updateTabState(binding.navSchedule, index == 1);
        updateTabState(binding.navMatchmaking, index == 2);
        updateTabState(binding.navProfile, index == 3);

        if (index == 0) AnimationHelper.bounceView(binding.navHome);
        else if (index == 1) AnimationHelper.bounceView(binding.navSchedule);
        else if (index == 2) AnimationHelper.bounceView(binding.navMatchmaking);
        else if (index == 3) AnimationHelper.bounceView(binding.navProfile);
    }

    private void updateTabState(View container, boolean isActive) {
        if (container instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) container;
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (child instanceof ImageView) {
                    ((ImageView) child).setColorFilter(isActive ? COLOR_ACTIVE : COLOR_INACTIVE);
                } else if (child instanceof TextView) {
                    ((TextView) child).setTextColor(isActive ? COLOR_ACTIVE : COLOR_INACTIVE);
                }
            }
        }
    }

    public void navigateToSchedule() {
        selectTab(1, new MyScheduleFragment());
    }

    public void navigateToMatchmaking() {
        selectTab(2, new MatchmakingFragment());
    }
}