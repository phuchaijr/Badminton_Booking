package com.example.badmintongo;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import com.example.badmintongo.databinding.ActivityBookingBinding;
import com.example.badmintongo.network.ApiClient;
import com.example.badmintongo.network.VenueApiService;
import com.example.badmintongo.network.model.ApiResponse;
import com.example.badmintongo.network.model.CourtResponse;
import com.example.badmintongo.network.model.VenueDetailResponse;
import com.example.badmintongo.network.model.VenueResponse;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class BookingActivity extends AppCompatActivity {

    private ActivityBookingBinding binding;
    private VenueApiService venueApiService;
    private TimeSlotAdapter adapter;
    private final List<TimeSlot> slotList = new ArrayList<>();
    private final List<CourtResponse> realCourts = new ArrayList<>();

    private long venueId = 1L;
    private String venueName = "BADMINTONGO • Quận 7";
    private String venueAddress = "123 Nguyễn Thị Thập, Quận 7, TP. HCM";
    private int openHour = 6;
    private int closeHour = 23;

    private final Calendar todayCal = normalizeMidnight(Calendar.getInstance());
    private final Calendar baseDate = (Calendar) todayCal.clone();
    private int selectedDateIndex = 0;

    private String selectedCourtName = "Sân 1";
    private int selectedCourtIndex = 0;
    private int selectedSlotsCount = 0;
    private int selectedTotalPrice = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBookingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SystemBarHelper.setupEdgeToEdgeWithBottomBar(this, binding.getRoot().getChildAt(0), binding.bottomBookingBar);
        AnimationHelper.applyPressEffect(binding.btnContinuePayment);

        venueApiService = ApiClient.getClient(this).create(VenueApiService.class);

        if (getIntent() != null) {
            venueId = getIntent().getLongExtra("VENUE_ID", 1L);
            String extraVenueName = getIntent().getStringExtra("VENUE_NAME");
            String extraAddress = getIntent().getStringExtra("VENUE_ADDRESS");
            if (extraVenueName != null && !extraVenueName.trim().isEmpty()) {
                venueName = extraVenueName.trim();
            }
            if (extraAddress != null && !extraAddress.trim().isEmpty()) {
                venueAddress = extraAddress.trim();
            }
        }
        binding.tvBookingVenueSubtitle.setText(venueName);

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnMapsBooking.setOnClickListener(v -> {
            Intent intent = new Intent(BookingActivity.this, DirectionActivity.class);
            intent.putExtra("VENUE_NAME", venueName);
            intent.putExtra("VENUE_ADDRESS", venueAddress);
            startActivity(intent);
        });

        binding.btnPickDate.setOnClickListener(v -> openDatePicker());
        binding.tvMonthYear.setOnClickListener(v -> openDatePicker());
        binding.cardDate1.setOnClickListener(v -> selectDate(0));
        binding.cardDate2.setOnClickListener(v -> selectDate(1));
        binding.cardDate3.setOnClickListener(v -> selectDate(2));

        binding.cardCourt1.setOnClickListener(v -> selectCourt(0));
        binding.cardCourt2.setOnClickListener(v -> selectCourt(1));
        binding.cardCourt3.setOnClickListener(v -> selectCourt(2));

        binding.rvTimeSlots.setLayoutManager(new GridLayoutManager(this, 3));
        adapter = new TimeSlotAdapter(slotList, (totalSelected, totalPrice) -> {
            selectedSlotsCount = totalSelected;
            selectedTotalPrice = totalPrice;
            AnimationHelper.vibrateLight(binding.rvTimeSlots);
            updateSummaryFooter();
        });
        binding.rvTimeSlots.setAdapter(adapter);

        renderDateCards();
        updateTimeSlotTitle();
        rebuildSlotsForSelection();

        binding.btnContinuePayment.setOnClickListener(v -> {
            if (selectedSlotsCount == 0) {
                AnimationHelper.shakeError(binding.bottomBookingBar);
                Toast.makeText(this, "Vui lòng chọn ít nhất 1 khung giờ trước khi thanh toán", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(BookingActivity.this, PaymentConfirmationActivity.class);
            intent.putExtra("VENUE_NAME", venueName);
            intent.putExtra("COURT_NAME", selectedCourtName);
            intent.putExtra("BOOKING_DATE", formatDateShort(getSelectedCalendar()));
            intent.putExtra("TIME_RANGE", buildSelectedTimeSummary());
            intent.putExtra("TOTAL_PRICE", selectedTotalPrice);
            int deposit = Math.min(selectedTotalPrice, Math.max(100000, ((selectedTotalPrice * 30 / 100) / 1000) * 1000));
            intent.putExtra("DEPOSIT_AMOUNT", deposit);
            startActivity(intent);
        });

        if (venueId > 0) {
            loadCourtsFromVenue(venueId);
        }
    }

    private void openDatePicker() {
        Calendar selected = getSelectedCalendar();
        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    baseDate.set(year, month, dayOfMonth);
                    normalizeMidnight(baseDate);
                    selectedDateIndex = 0;
                    renderDateCards();
                    rebuildSlotsForSelection();
                },
                selected.get(Calendar.YEAR),
                selected.get(Calendar.MONTH),
                selected.get(Calendar.DAY_OF_MONTH)
        );
        dialog.getDatePicker().setMinDate(todayCal.getTimeInMillis());
        dialog.show();
    }

    private void selectDate(int index) {
        if (selectedDateIndex == index) return;
        selectedDateIndex = index;
        renderDateCards();
        rebuildSlotsForSelection();
    }

    private void renderDateCards() {
        LinearLayout[] cards = {binding.cardDate1, binding.cardDate2, binding.cardDate3};
        TextView[] dows = {binding.tvDate1Dow, binding.tvDate2Dow, binding.tvDate3Dow};
        TextView[] days = {binding.tvDate1Day, binding.tvDate2Day, binding.tvDate3Day};

        for (int i = 0; i < 3; i++) {
            Calendar cal = (Calendar) baseDate.clone();
            cal.add(Calendar.DAY_OF_MONTH, i);
            boolean isSelected = (i == selectedDateIndex);

            dows[i].setText(isSameDay(cal, todayCal) ? "Hôm nay" : getDayOfWeekLabel(cal));
            days[i].setText(String.valueOf(cal.get(Calendar.DAY_OF_MONTH)));

            cards[i].setBackgroundResource(isSelected ? R.drawable.bg_button_neon : R.drawable.bg_card_rounded);
            dows[i].setTextColor(Color.parseColor(isSelected ? "#0B0E09" : "#828A7F"));
            days[i].setTextColor(Color.parseColor(isSelected ? "#0B0E09" : "#FFFFFF"));
        }

        Calendar active = getSelectedCalendar();
        binding.tvMonthYear.setText(String.format(Locale.US,
                "Tháng %d, %d", active.get(Calendar.MONTH) + 1, active.get(Calendar.YEAR)));
    }

    private Calendar getSelectedCalendar() {
        Calendar cal = (Calendar) baseDate.clone();
        cal.add(Calendar.DAY_OF_MONTH, selectedDateIndex);
        return cal;
    }

    private void loadCourtsFromVenue(long id) {
        venueApiService.getVenueDetail(id).enqueue(new Callback<ApiResponse<VenueDetailResponse>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<VenueDetailResponse>> call,
                                   @NonNull Response<ApiResponse<VenueDetailResponse>> response) {
                if (isFinishing() || isDestroyed()) return;
                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    VenueDetailResponse detail = response.body().getData();
                    VenueResponse venue = detail.getVenue();
                    if (venue != null) {
                        venueName = venue.getDisplayTitle();
                        if (!venue.getFullAddress().isEmpty()) {
                            venueAddress = venue.getFullAddress();
                        }
                        binding.tvBookingVenueSubtitle.setText(venueName);
                        applyVenueOperatingHours(venue.getOpenTime(), venue.getCloseTime());
                    }

                    List<CourtResponse> courts = detail.getCourts();
                    if (courts != null && !courts.isEmpty()) {
                        realCourts.clear();
                        realCourts.addAll(courts);
                        bindRealCourtCards();
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<VenueDetailResponse>> call, @NonNull Throwable t) {
            }
        });
    }

    private void applyVenueOperatingHours(String rawOpen, String rawClose) {
        int parsedOpen = parseHour(rawOpen, 6);
        int parsedClose = parseHour(rawClose, 23);
        if (parsedOpen >= 0 && parsedClose <= 24 && parsedClose > parsedOpen) {
            openHour = parsedOpen;
            closeHour = parsedClose;
            updateTimeSlotTitle();
            rebuildSlotsForSelection();
        }
    }

    private int parseHour(String rawTime, int fallback) {
        if (rawTime == null || rawTime.trim().length() < 2) return fallback;
        try {
            return Integer.parseInt(rawTime.trim().substring(0, 2));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private void updateTimeSlotTitle() {
        binding.tvTimeSlotTitle.setText(String.format(Locale.US,
                "Chọn giờ ra sân ⏱ (%02d:00 – %02d:00)", openHour, closeHour));
    }

    private void bindRealCourtCards() {
        LinearLayout[] cards = {binding.cardCourt1, binding.cardCourt2, binding.cardCourt3};
        TextView[] names = {binding.tvCourt1Name, binding.tvCourt2Name, binding.tvCourt3Name};
        TextView[] statuses = {binding.tvCourt1Status, binding.tvCourt2Status, binding.tvCourt3Status};

        int firstActive = -1;
        for (int i = 0; i < cards.length; i++) {
            if (i < realCourts.size()) {
                CourtResponse court = realCourts.get(i);
                cards[i].setVisibility(View.VISIBLE);
                names[i].setText(court.getName());
                boolean active = court.isActive();
                cards[i].setEnabled(active);
                cards[i].setAlpha(active ? 1.0f : 0.45f);
                statuses[i].setText(active ? "Còn trống" : "Bảo trì");
                if (active && firstActive == -1) {
                    firstActive = i;
                }
            } else {
                cards[i].setVisibility(View.GONE);
            }
        }
        selectCourt(firstActive != -1 ? firstActive : 0);
    }

    private void selectCourt(int index) {
        LinearLayout[] cards = {binding.cardCourt1, binding.cardCourt2, binding.cardCourt3};
        TextView[] names = {binding.tvCourt1Name, binding.tvCourt2Name, binding.tvCourt3Name};
        TextView[] statuses = {binding.tvCourt1Status, binding.tvCourt2Status, binding.tvCourt3Status};

        if (index < 0 || index >= cards.length || cards[index].getVisibility() != View.VISIBLE) {
            return;
        }
        selectedCourtIndex = index;
        selectedCourtName = names[index].getText().toString();

        for (int i = 0; i < cards.length; i++) {
            if (cards[i].getVisibility() != View.VISIBLE) continue;
            boolean isSelected = (i == selectedCourtIndex);
            cards[i].setBackgroundResource(isSelected ? R.drawable.bg_button_neon : R.drawable.bg_card_rounded);
            names[i].setTextColor(Color.parseColor(isSelected ? "#0B0E09" : "#FFFFFF"));
            statuses[i].setTextColor(Color.parseColor(isSelected ? "#0B0E09" : "#828A7F"));

            boolean isAvailable = i >= realCourts.size() || realCourts.get(i).isActive();
            statuses[i].setText(isSelected ? "Đang chọn" : (isAvailable ? "Còn trống" : "Bảo trì"));
        }
        rebuildSlotsForSelection();
    }

    private void rebuildSlotsForSelection() {
        slotList.clear();
        selectedSlotsCount = 0;
        selectedTotalPrice = 0;

        Calendar selectedCal = getSelectedCalendar();
        boolean isToday = isSameDay(selectedCal, todayCal);
        int currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        boolean isWeekend = isWeekendDay(selectedCal);
        int daySeed = selectedCal.get(Calendar.DAY_OF_YEAR);

        for (int hour = openHour; hour < closeHour; hour++) {
            boolean isPast = isToday && hour <= currentHour;
            boolean isBooked = !isPast && isSampleBooked(hour, selectedCourtIndex, daySeed);
            int price = calculateSlotPrice(hour, isWeekend);
            slotList.add(new TimeSlot(hour, hour + 1, price, isBooked, isPast));
        }

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
        updateSummaryFooter();
    }

    private int calculateSlotPrice(int startHour, boolean isWeekend) {
        if (startHour >= 11 && startHour < 15) {
            return 100000;
        }
        if (startHour >= 17 && startHour < 21) {
            return isWeekend ? 180000 : 160000;
        }
        if (startHour >= 21) {
            return 130000;
        }
        return isWeekend ? 140000 : 120000;
    }

    private boolean isSampleBooked(int hour, int courtIndex, int daySeed) {
        int pattern = (courtIndex + daySeed) % 3;
        if (pattern == 0) {
            return hour == 18 || hour == 19;
        } else if (pattern == 1) {
            return hour == 8 || hour == 17 || hour == 20;
        }
        return hour == 9 || hour == 19;
    }

    private void updateSummaryFooter() {
        String dateText = formatDateShort(getSelectedCalendar());
        if (selectedSlotsCount > 0) {
            String formattedPrice = String.format(Locale.US, "%,dđ", selectedTotalPrice).replace(',', '.');
            AnimationHelper.popTextUpdate(binding.tvTotalPrice, formattedPrice);
            binding.tvCourtSlotSummary.setText(selectedCourtName + " • " + buildSelectedTimeSummary());
            binding.tvDurationSubtitle.setText(selectedSlotsCount + " giờ • " + dateText);
        } else {
            AnimationHelper.popTextUpdate(binding.tvTotalPrice, "0đ");
            binding.tvCourtSlotSummary.setText(selectedCourtName + " • Vui lòng chọn ca giờ");
            binding.tvDurationSubtitle.setText("Ngày " + dateText + " • Chưa chọn khung giờ");
        }
    }

    private String buildSelectedTimeSummary() {
        List<TimeSlot> selected = new ArrayList<>();
        for (TimeSlot slot : slotList) {
            if (slot.isSelected()) {
                selected.add(slot);
            }
        }
        if (selected.isEmpty()) {
            return "";
        }

        List<String> grouped = new ArrayList<>();
        int rangeStart = selected.get(0).getStartHour();
        int rangeEnd = selected.get(0).getEndHour();

        for (int i = 1; i < selected.size(); i++) {
            TimeSlot next = selected.get(i);
            if (next.getStartHour() == rangeEnd) {
                rangeEnd = next.getEndHour();
            } else {
                grouped.add(formatHourRange(rangeStart, rangeEnd));
                rangeStart = next.getStartHour();
                rangeEnd = next.getEndHour();
            }
        }
        grouped.add(formatHourRange(rangeStart, rangeEnd));
        return String.join(", ", grouped);
    }

    private String formatHourRange(int startHour, int endHour) {
        return String.format(Locale.US, "%02d:00–%02d:00", startHour, endHour);
    }

    private String formatDateShort(Calendar cal) {
        return String.format(Locale.US, "%s, %02d/%02d/%d",
                getDayOfWeekLabel(cal),
                cal.get(Calendar.DAY_OF_MONTH),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.YEAR));
    }

    private String getDayOfWeekLabel(Calendar cal) {
        switch (cal.get(Calendar.DAY_OF_WEEK)) {
            case Calendar.SUNDAY:
                return "CN";
            case Calendar.MONDAY:
                return "T2";
            case Calendar.TUESDAY:
                return "T3";
            case Calendar.WEDNESDAY:
                return "T4";
            case Calendar.THURSDAY:
                return "T5";
            case Calendar.FRIDAY:
                return "T6";
            case Calendar.SATURDAY:
                return "T7";
            default:
                return "";
        }
    }

    private boolean isWeekendDay(Calendar cal) {
        int dow = cal.get(Calendar.DAY_OF_WEEK);
        return dow == Calendar.SATURDAY || dow == Calendar.SUNDAY;
    }

    private static Calendar normalizeMidnight(Calendar cal) {
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    private static boolean isSameDay(Calendar a, Calendar b) {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }
}
