package com.example.badmintongo;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.example.badmintongo.databinding.ActivityCourtDetailBinding;
import com.example.badmintongo.network.ApiClient;
import com.example.badmintongo.network.VenueApiService;
import com.example.badmintongo.network.model.ApiResponse;
import com.example.badmintongo.network.model.CourtResponse;
import com.example.badmintongo.network.model.VenueDetailResponse;
import com.example.badmintongo.network.model.VenueResponse;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CourtDetailActivity extends AppCompatActivity {

    private ActivityCourtDetailBinding binding;
    private VenueApiService venueApiService;
    private boolean isFavorite = false;

    private long venueId = 1L;
    private String currentVenueName = "BADMINTONGO - Quận 7";
    private String currentVenueAddress = "Số 123 Đường Nguyễn Thị Thập, P. Tân Hưng, Quận 7, TP. HCM";
    private String currentPhone = "0908123456";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCourtDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SystemBarHelper.setupEdgeToEdgeScrollable(this, binding.getRoot());
        AnimationHelper.applyPressEffect(
                binding.btnOpenMapsLink,
                binding.btnCallDirect,
                binding.btnOpenChatOwner
        );

        venueApiService = ApiClient.getClient(this).create(VenueApiService.class);

        if (getIntent() != null) {
            venueId = getIntent().getLongExtra("VENUE_ID", 1L);
            String name = getIntent().getStringExtra("VENUE_NAME");
            String address = getIntent().getStringExtra("VENUE_ADDRESS");
            String phone = getIntent().getStringExtra("VENUE_PHONE");
            String hours = getIntent().getStringExtra("VENUE_HOURS");
            String owner = getIntent().getStringExtra("VENUE_OWNER");

            if (name != null && !name.isEmpty()) {
                currentVenueName = name;
                binding.tvCourtTitle.setText(name);
            }
            if (address != null && !address.isEmpty()) {
                currentVenueAddress = address;
                binding.tvCourtAddress.setText("📍 " + address);
            }
            if (phone != null && !phone.isEmpty()) {
                currentPhone = phone.replaceAll("\\s+", "");
                binding.tvPhoneNumber.setText(phone + "  ❐");
            }
            if (hours != null && !hours.isEmpty()) {
                binding.tvCourtHours.setText("🕒 Giờ mở cửa: " + hours + "  •  ● Đang mở cửa • Online");
            }
            if (owner != null && !owner.isEmpty()) {
                binding.tvOwnerName.setText(owner);
            }
        }

        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnFavorite.setOnClickListener(v -> {
            isFavorite = !isFavorite;
            AnimationHelper.bounceView(binding.btnFavorite);
            binding.btnFavorite.setColorFilter(isFavorite ? 0xFFFF5252 : 0xFF828A7F);
            Toast.makeText(this, isFavorite ? "Đã lưu vào sân yêu thích" : "Đã bỏ lưu sân", Toast.LENGTH_SHORT).show();
        });

        binding.btnOpenMapsLink.setOnClickListener(v -> {
            Intent intent = new Intent(CourtDetailActivity.this, DirectionActivity.class);
            intent.putExtra("VENUE_NAME", currentVenueName);
            intent.putExtra("VENUE_ADDRESS", currentVenueAddress);
            startActivity(intent);
        });

        binding.tvPhoneNumber.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("CourtPhone", currentPhone);
            if (cm != null) {
                cm.setPrimaryClip(clip);
                Toast.makeText(this, "Đã sao chép: " + currentPhone, Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnCallDirect.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + currentPhone));
            startActivity(intent);
        });

        binding.btnOpenChatOwner.setOnClickListener(v -> {
            Intent intent = new Intent(CourtDetailActivity.this, ChatActivity.class);
            startActivity(intent);
        });

        if (venueId > 0) {
            loadVenueDetail(venueId);
        }
    }

    private void loadVenueDetail(long id) {
        venueApiService.getVenueDetail(id).enqueue(new Callback<ApiResponse<VenueDetailResponse>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<VenueDetailResponse>> call,
                                   @NonNull Response<ApiResponse<VenueDetailResponse>> response) {
                if (isFinishing() || isDestroyed()) return;
                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    VenueDetailResponse detail = response.body().getData();
                    VenueResponse venue = detail.getVenue();
                    List<CourtResponse> courts = detail.getCourts();

                    if (venue != null) {
                        currentVenueName = venue.getDisplayTitle();
                        binding.tvCourtTitle.setText(currentVenueName);

                        if (!venue.getFullAddress().isEmpty()) {
                            currentVenueAddress = venue.getFullAddress();
                            binding.tvCourtAddress.setText("📍 " + currentVenueAddress);
                        }

                        String statusText = venue.isActive() ? "● Đang mở cửa" : "● Tạm đóng";
                        String courtCountText = courts != null && !courts.isEmpty()
                                ? " • " + courts.size() + " sân con"
                                : "";
                        binding.tvCourtHours.setText("🕒 Giờ mở cửa: "
                                + venue.getFormattedOpenHours() + "  •  " + statusText + courtCountText);

                        if (venue.getOwnerName() != null && !venue.getOwnerName().isEmpty()) {
                            binding.tvOwnerName.setText(venue.getOwnerName());
                        }
                        if (venue.getPhone() != null && !venue.getPhone().isEmpty()) {
                            currentPhone = venue.getPhone().replaceAll("\\s+", "");
                            binding.tvPhoneNumber.setText(venue.getPhone() + "  ❐");
                        }
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<VenueDetailResponse>> call, @NonNull Throwable t) {
            }
        });
    }
}
