package com.example.badmintongo;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.badmintongo.databinding.FragmentHomeBinding;
import com.example.badmintongo.network.ApiClient;
import com.example.badmintongo.network.SessionManager;
import com.example.badmintongo.network.VenueApiService;
import com.example.badmintongo.network.model.ApiResponse;
import com.example.badmintongo.network.model.PageResponse;
import com.example.badmintongo.network.model.VenueResponse;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private static final String WEATHER_URL =
            "https://api.open-meteo.com/v1/forecast?latitude=10.7326&longitude=106.7218"
                    + "&current=temperature_2m,weather_code&hourly=precipitation_probability&forecast_days=1";

    private FragmentHomeBinding binding;
    private SessionManager sessionManager;
    private VenueApiService venueApiService;
    private final OkHttpClient weatherHttpClient = new OkHttpClient();

    private long primaryVenueId = 1L;
    private String primaryVenueName = "BADMINTONGO • Quận 7";
    private String primaryVenueAddress = "Số 123 Đường Nguyễn Thị Thập, P. Tân Hưng, Quận 7, TP. HCM";
    private VenueResponse venue1;
    private VenueResponse venue2;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        venueApiService = ApiClient.getClient(requireContext()).create(VenueApiService.class);

        String userName = sessionManager.getUserName();
        binding.tvGreeting.setText("Chào " + userName + " 👋");

        View.OnClickListener openBooking = v -> {
            Intent intent = new Intent(getContext(), BookingActivity.class);
            intent.putExtra("VENUE_ID", primaryVenueId);
            intent.putExtra("VENUE_NAME", primaryVenueName);
            intent.putExtra("VENUE_ADDRESS", primaryVenueAddress);
            startActivity(intent);
        };
        binding.btnQuickBooking.setOnClickListener(openBooking);
        binding.btnBannerBookNow.setOnClickListener(openBooking);

        binding.cardSmashArena.setOnClickListener(v -> openCourtDetail(venue1, 1L));
        binding.cardVietSport.setOnClickListener(v -> openCourtDetail(venue2, 2L));

        View.OnClickListener openDirection = v -> {
            Intent intent = new Intent(getContext(), DirectionActivity.class);
            intent.putExtra("VENUE_NAME", primaryVenueName);
            intent.putExtra("VENUE_ADDRESS", primaryVenueAddress);
            startActivity(intent);
        };
        binding.tvViewMap.setOnClickListener(openDirection);
        binding.btnMapsHeader.setOnClickListener(openDirection);

        binding.btnQuickShop.setOnClickListener(v ->
                startActivity(new Intent(getContext(), ShopActivity.class)));

        binding.btnQuickQr.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToSchedule();
            }
        });

        binding.btnQuickMatch.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToMatchmaking();
            }
        });

        AnimationHelper.applyPressEffect(
                binding.btnQuickQr,
                binding.btnQuickBooking,
                binding.btnQuickMatch,
                binding.btnQuickShop,
                binding.btnBannerBookNow,
                binding.cardSmashArena,
                binding.cardVietSport
        );
        AnimationHelper.animateViewsEntrance(
                binding.cardSmashArena,
                binding.cardVietSport
        );

        loadVenuesFromApi();
        loadWeatherFromOpenMeteo();
    }

    private void openCourtDetail(@Nullable VenueResponse venue, long fallbackId) {
        Intent intent = new Intent(getContext(), CourtDetailActivity.class);
        if (venue != null) {
            intent.putExtra("VENUE_ID", venue.getId() != null ? venue.getId() : fallbackId);
            intent.putExtra("VENUE_NAME", venue.getDisplayTitle());
            intent.putExtra("VENUE_ADDRESS", venue.getFullAddress());
            intent.putExtra("VENUE_PHONE", venue.getPhone());
            intent.putExtra("VENUE_HOURS", venue.getFormattedOpenHours());
            intent.putExtra("VENUE_OWNER", venue.getOwnerName());
        } else {
            intent.putExtra("VENUE_ID", fallbackId);
        }
        startActivity(intent);
    }

    private void loadVenuesFromApi() {
        venueApiService.searchVenues(null, null, 0, 10)
                .enqueue(new Callback<ApiResponse<PageResponse<VenueResponse>>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<PageResponse<VenueResponse>>> call,
                                           @NonNull Response<ApiResponse<PageResponse<VenueResponse>>> response) {
                        if (!isAdded() || binding == null) return;
                        if (response.isSuccessful() && response.body() != null
                                && response.body().isSuccess() && response.body().getData() != null) {
                            List<VenueResponse> venues = response.body().getData().getContent();
                            if (venues == null || venues.isEmpty()) {
                                return;
                            }

                            venue1 = venues.get(0);
                            if (venue1.getId() != null) {
                                primaryVenueId = venue1.getId();
                            }
                            primaryVenueName = venue1.getDisplayTitle();
                            if (!venue1.getFullAddress().isEmpty()) {
                                primaryVenueAddress = venue1.getFullAddress();
                            }

                            binding.tvVenue1Name.setText(venue1.getDisplayTitle());
                            binding.tvVenue1Meta.setText("Mở cửa: " + venue1.getFormattedOpenHours() + " • ★ 4.9");
                            binding.tvVenue1Price.setText(
                                    venue1.getAddress() != null && !venue1.getAddress().isEmpty()
                                            ? venue1.getAddress()
                                            : "Từ 160.000đ / giờ");

                            String locationText = formatLocation(venue1);
                            if (!locationText.isEmpty()) {
                                binding.tvCurrentLocation.setText("📍 " + locationText + "  ▼");
                            }

                            if (venues.size() >= 2) {
                                venue2 = venues.get(1);
                                binding.cardVietSport.setVisibility(View.VISIBLE);
                                binding.tvVenue2Name.setText(venue2.getDisplayTitle());
                                binding.tvVenue2Meta.setText("Mở cửa: " + venue2.getFormattedOpenHours() + " • ★ 4.8");
                                binding.tvVenue2Price.setText(
                                        venue2.getAddress() != null && !venue2.getAddress().isEmpty()
                                                ? venue2.getAddress()
                                                : "Từ 150.000đ / giờ");
                            } else {
                                venue2 = null;
                                binding.cardVietSport.setVisibility(View.GONE);
                            }
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<PageResponse<VenueResponse>>> call,
                                          @NonNull Throwable t) {
                    }
                });
    }

    private String formatLocation(VenueResponse venue) {
        if (venue == null) return "";
        String district = venue.getDistrict() != null ? venue.getDistrict().trim() : "";
        String city = venue.getCity() != null ? venue.getCity().trim() : "";
        if (!district.isEmpty() && !city.isEmpty()) {
            return district + ", " + city;
        }
        return !city.isEmpty() ? city : district;
    }

    private void loadWeatherFromOpenMeteo() {
        Request request = new Request.Builder().url(WEATHER_URL).get().build();
        weatherHttpClient.newCall(request).enqueue(new okhttp3.Callback() {
            @Override
            public void onFailure(@NonNull okhttp3.Call call, @NonNull IOException e) {
            }

            @Override
            public void onResponse(@NonNull okhttp3.Call call, @NonNull okhttp3.Response response) throws IOException {
                if (!response.isSuccessful() || response.body() == null) return;
                String json = response.body().string();
                try {
                    JsonObject root = JsonParser.parseString(json).getAsJsonObject();
                    JsonObject current = root.getAsJsonObject("current");
                    double temp = current.get("temperature_2m").getAsDouble();
                    int code = current.has("weather_code") ? current.get("weather_code").getAsInt() : 0;
                    String currentTime = current.has("time") ? current.get("time").getAsString() : "";

                    int rainProb = 20;
                    if (root.has("hourly") && root.get("hourly").isJsonObject()) {
                        JsonObject hourly = root.getAsJsonObject("hourly");
                        JsonArray times = hourly.getAsJsonArray("time");
                        JsonArray probs = hourly.getAsJsonArray("precipitation_probability");
                        if (probs != null && probs.size() > 0) {
                            rainProb = probs.get(0).getAsInt();
                            String hourPrefix = currentTime.length() >= 13 ? currentTime.substring(0, 13) : "";
                            if (!hourPrefix.isEmpty() && times != null) {
                                for (int i = 0; i < times.size() && i < probs.size(); i++) {
                                    if (times.get(i).getAsString().startsWith(hourPrefix)) {
                                        rainProb = probs.get(i).getAsInt();
                                        break;
                                    }
                                }
                            }
                        }
                    }

                    String emoji = resolveWeatherEmoji(code);
                    String tempText = String.format(Locale.getDefault(), "%s %d°C", emoji, Math.round(temp));
                    String rainText = String.format(Locale.getDefault(), "Mưa %d%%", rainProb);

                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            if (!isAdded() || binding == null) return;
                            binding.tvWeatherTemp.setText(tempText);
                            binding.tvWeatherRain.setText(rainText);
                        });
                    }
                } catch (Exception ignored) {
                }
            }
        });
    }

    private String resolveWeatherEmoji(int weatherCode) {
        if (weatherCode >= 95) return "⛈️";
        if (weatherCode >= 51) return "🌧️";
        if (weatherCode >= 1 && weatherCode <= 48) return "⛅";
        return "☀️";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
