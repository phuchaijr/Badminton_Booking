package com.example.badmintongo;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.badmintongo.databinding.ActivityDirectionBinding;

public class DirectionActivity extends AppCompatActivity {
    private ActivityDirectionBinding binding;
    private String venueName = "BADMINTONGO";
    private String venueAddress = "123 Nguyễn Thị Thập, Quận 7, TP. HCM";
    private String travelMode = "b"; // b: 2-wheeler/bike, d: drive, w: walk

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDirectionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SystemBarHelper.setupEdgeToEdgeWithBottomBar(this, binding.topBarDirection, binding.bottomSheetDirection);
        AnimationHelper.applyPressEffect(binding.btnStartNavigation, binding.btnMoto, binding.btnCar, binding.btnWalk);

        if (getIntent() != null) {
            String name = getIntent().getStringExtra("VENUE_NAME");
            String address = getIntent().getStringExtra("VENUE_ADDRESS");
            if (name != null && !name.trim().isEmpty()) {
                venueName = name.trim();
            }
            if (address != null && !address.trim().isEmpty()) {
                venueAddress = address.trim();
            }
        }

        binding.tvDestinationAddress.setText("📍  " + venueName + " • " + venueAddress);

        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnMoto.setOnClickListener(v -> selectTravelMode("b"));
        binding.btnCar.setOnClickListener(v -> selectTravelMode("d"));
        binding.btnWalk.setOnClickListener(v -> selectTravelMode("w"));

        binding.btnStartNavigation.setOnClickListener(v -> openGoogleMapsNavigation());
    }

    private void selectTravelMode(String mode) {
        travelMode = mode;

        updateTabVisual(binding.btnMoto, "b".equals(mode));
        updateTabVisual(binding.btnCar, "d".equals(mode));
        updateTabVisual(binding.btnWalk, "w".equals(mode));

        if ("b".equals(mode)) {
            binding.tvEtaDistance.setText("8 phút (2,4 km)");
            binding.tvTrafficStatus.setText("● Giao thông thông thoáng (Xe máy)");
        } else if ("d".equals(mode)) {
            binding.tvEtaDistance.setText("11 phút (2,6 km)");
            binding.tvTrafficStatus.setText("● Tuyến đường thuận tiện cho ô tô");
        } else {
            binding.tvEtaDistance.setText("28 phút (2,2 km)");
            binding.tvTrafficStatus.setText("● Lộ trình đi bộ ngắn nhất");
        }
    }

    private void updateTabVisual(androidx.appcompat.widget.AppCompatButton btn, boolean active) {
        btn.setBackgroundResource(active ? R.drawable.bg_button_neon : R.drawable.bg_card_rounded);
        btn.setTextColor(Color.parseColor(active ? "#0B0E09" : "#828A7F"));
    }

    private void openGoogleMapsNavigation() {
        String query = Uri.encode(venueName + ", " + venueAddress);
        Uri gmmIntentUri = Uri.parse("google.navigation:q=" + query + "&mode=" + travelMode);
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");
        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            Uri webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=" + query);
            startActivity(new Intent(Intent.ACTION_VIEW, webUri));
        }
    }
}
