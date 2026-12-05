package com.example.badmintongo;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.example.badmintongo.databinding.ActivityPaymentConfirmationBinding;
import java.util.Locale;
import java.util.Random;

public class PaymentConfirmationActivity extends AppCompatActivity {
    private static final String BANK_BIN = "VCB";
    private static final String BANK_ACCOUNT = "1029886604";
    private static final String BANK_ACCOUNT_NAME = "BADMINTONGO";

    private ActivityPaymentConfirmationBinding binding;
    private CountDownTimer timer;
    private String transferCode = "SM0407A6";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPaymentConfirmationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SystemBarHelper.setupEdgeToEdgeWithBottomBar(this, binding.getRoot().getChildAt(0), binding.bottomPaymentAction);
        AnimationHelper.startPulseAnimation(binding.tvCountdown);
        AnimationHelper.applyPressEffect(binding.btnOpenBankingApp, binding.btnSaveQr);

        binding.btnBack.setOnClickListener(v -> finish());

        String venueName = "BADMINTONGO";
        String courtName = "Sân 1";
        String bookingDate = "";
        String timeRange = "19:00–20:30";
        int totalPrice = 225000;
        int depositAmount = 100000;

        if (getIntent() != null) {
            String extraVenue = getIntent().getStringExtra("VENUE_NAME");
            String extraCourt = getIntent().getStringExtra("COURT_NAME");
            String extraDate = getIntent().getStringExtra("BOOKING_DATE");
            String extraTime = getIntent().getStringExtra("TIME_RANGE");
            if (extraVenue != null && !extraVenue.isEmpty()) venueName = extraVenue;
            if (extraCourt != null && !extraCourt.isEmpty()) courtName = extraCourt;
            if (extraDate != null && !extraDate.isEmpty()) bookingDate = extraDate;
            if (extraTime != null && !extraTime.isEmpty()) timeRange = extraTime;
            totalPrice = getIntent().getIntExtra("TOTAL_PRICE", 225000);
            depositAmount = getIntent().getIntExtra("DEPOSIT_AMOUNT", 100000);
            if (getIntent().hasExtra("TOTAL_PRICE")) {
                binding.rowExtraFee.setVisibility(View.GONE);
            }
        }

        transferCode = generateBookingCode();

        String courtDateDisplay = bookingDate.isEmpty()
                ? (courtName + " • " + venueName)
                : (courtName + " • " + bookingDate);
        binding.tvBookingCourtDate.setText(courtDateDisplay);
        binding.tvBookingTimeRange.setText(timeRange);
        binding.tvCourtFee.setText(formatVnd(totalPrice));
        binding.tvDepositAmount.setText(formatVnd(depositAmount));
        binding.tvTransferContent.setText("Nội dung: [" + transferCode + "] ❐");

        String vietQrUrl = "https://img.vietqr.io/image/" + BANK_BIN + "-" + BANK_ACCOUNT
                + "-compact2.png?amount=" + depositAmount
                + "&addInfo=" + Uri.encode(transferCode)
                + "&accountName=" + Uri.encode(BANK_ACCOUNT_NAME);
        Glide.with(this)
                .load(vietQrUrl)
                .placeholder(android.R.drawable.ic_menu_camera)
                .error(android.R.drawable.ic_menu_camera)
                .into(binding.ivBankQr);

        binding.tvBankNumber.setOnClickListener(v -> copyText("BankAccount", BANK_ACCOUNT, "Đã sao chép STK: " + BANK_ACCOUNT));
        binding.tvTransferContent.setOnClickListener(v -> copyText("TransferCode", transferCode, "Đã sao chép nội dung CK: " + transferCode));

        timer = new CountDownTimer(10 * 60 * 1000L, 1000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                int minutes = (int) (millisUntilFinished / 1000) / 60;
                int seconds = (int) (millisUntilFinished / 1000) % 60;
                binding.tvCountdown.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
            }

            @Override
            public void onFinish() {
                binding.tvCountdown.setText("Hết giờ giữ chỗ!");
            }
        }.start();

        binding.btnOpenBankingApp.setOnClickListener(v -> {
            Toast.makeText(this, "Đã xác nhận giữ chỗ #" + transferCode, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        });

        binding.btnSaveQr.setOnClickListener(v ->
                Toast.makeText(this, "Đã lưu ảnh mã VietQR #" + transferCode, Toast.LENGTH_SHORT).show());
    }

    private void copyText(String label, String text, String toastMessage) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText(label, text));
            Toast.makeText(this, toastMessage, Toast.LENGTH_SHORT).show();
        }
    }

    private String formatVnd(int amount) {
        return String.format(Locale.US, "%,dđ", amount).replace(',', '.');
    }

    private String generateBookingCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random random = new Random();
        StringBuilder sb = new StringBuilder("BG");
        for (int i = 0; i < 6; i++) {
            sb.append(chars.charAt(random.nextInt(chars.length())));
        }
        return sb.toString();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) timer.cancel();
    }
}
