package com.example.badmintongo;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.example.badmintongo.databinding.ActivityOtpVerificationBinding;
import com.example.badmintongo.network.ApiClient;
import com.example.badmintongo.network.AuthApiService;
import com.example.badmintongo.network.model.ApiResponse;
import com.example.badmintongo.network.model.ForgotPasswordRequest;
import com.example.badmintongo.network.model.VerifyOtpRequest;
import com.example.badmintongo.network.model.VerifyOtpResponse;
import java.util.Locale;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OtpVerificationActivity extends AppCompatActivity {

    private ActivityOtpVerificationBinding binding;
    private AuthApiService authApiService;
    private final StringBuilder otpBuilder = new StringBuilder();
    private TextView[] otpBoxes;
    private CountDownTimer resendTimer;
    private boolean canResend = false;

    private String flowType = "REGISTER";
    private String userName = "Minh Anh";
    private String phoneNumber = "090 123 4567";
    private String email = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOtpVerificationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SystemBarHelper.setupEdgeToEdgeWithBottomBar(this, binding.btnBack, binding.tvSecurityNote);
        AnimationHelper.applyPressEffect(binding.btnConfirm);

        authApiService = ApiClient.getClient(this).create(AuthApiService.class);

        if (getIntent() != null) {
            if (getIntent().hasExtra("FLOW_TYPE")) {
                flowType = getIntent().getStringExtra("FLOW_TYPE");
            }
            if (getIntent().hasExtra("USER_NAME")) {
                userName = getIntent().getStringExtra("USER_NAME");
            }
            if (getIntent().hasExtra("PHONE_NUMBER")) {
                phoneNumber = getIntent().getStringExtra("PHONE_NUMBER");
            }
            if (getIntent().hasExtra("EMAIL")) {
                email = getIntent().getStringExtra("EMAIL");
            }
        }
        if ((email == null || email.isEmpty()) && phoneNumber != null && phoneNumber.contains("@")) {
            email = phoneNumber;
        }

        binding.btnBack.setOnClickListener(v -> finish());
        binding.btnChangePhone.setOnClickListener(v -> finish());

        if ("FORGOT_PASSWORD".equals(flowType)) {
            binding.tvStep.setText("Bước 2/2: Xác minh mã OTP qua Email");
            binding.tvPrompt.setText("Nhập mã 6 số vừa gửi đến " + email);
            binding.tvSubPrompt.setText("Vui lòng kiểm tra hộp thư đến hoặc thư rác");
            binding.btnChangePhone.setText("Đổi email");
        } else {
            binding.tvPrompt.setText("Nhập mã 6 số vừa gửi đến " + phoneNumber);
        }

        otpBoxes = new TextView[]{
                binding.tvOtp1, binding.tvOtp2, binding.tvOtp3,
                binding.tvOtp4, binding.tvOtp5, binding.tvOtp6
        };

        int[] numButtonIds = {
                binding.btnKey0.getId(), binding.btnKey1.getId(), binding.btnKey2.getId(),
                binding.btnKey3.getId(), binding.btnKey4.getId(), binding.btnKey5.getId(),
                binding.btnKey6.getId(), binding.btnKey7.getId(), binding.btnKey8.getId(),
                binding.btnKey9.getId()
        };

        for (int id : numButtonIds) {
            Button btn = findViewById(id);
            btn.setOnClickListener(v -> appendDigit(btn.getText().toString()));
        }

        binding.btnKeyBackspace.setOnClickListener(v -> removeLastDigit());

        binding.btnConfirm.setOnClickListener(v -> handleVerificationSuccess());

        binding.btnResend.setOnClickListener(v -> {
            if (!canResend) return;
            if ("FORGOT_PASSWORD".equals(flowType) && email != null && !email.isEmpty()) {
                resendOtpEmail();
            } else {
                startResendCountdown();
                Toast.makeText(this, "Đã gửi lại mã OTP", Toast.LENGTH_SHORT).show();
            }
        });

        updateDisplay();
        startResendCountdown();
    }

    private void startResendCountdown() {
        if (resendTimer != null) {
            resendTimer.cancel();
        }
        canResend = false;
        binding.btnResend.setEnabled(false);
        binding.btnResend.setTextColor(Color.parseColor("#828A7F"));

        resendTimer = new CountDownTimer(60_000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long sec = millisUntilFinished / 1000;
                binding.tvResendTimer.setText(String.format(Locale.getDefault(), "Gửi lại mã sau 00:%02d", sec));
            }

            @Override
            public void onFinish() {
                canResend = true;
                binding.tvResendTimer.setText("Chưa nhận được mã?");
                binding.btnResend.setEnabled(true);
                binding.btnResend.setTextColor(Color.parseColor("#CCFF00"));
            }
        }.start();
    }

    private void resendOtpEmail() {
        canResend = false;
        binding.btnResend.setEnabled(false);
        authApiService.forgotPassword(new ForgotPasswordRequest(email)).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Void>> call,
                                   @NonNull Response<ApiResponse<Void>> response) {
                if (isFinishing() || isDestroyed()) return;
                if (response.isSuccessful()) {
                    Toast.makeText(OtpVerificationActivity.this,
                            "Đã gửi lại mã OTP tới " + email, Toast.LENGTH_SHORT).show();
                    startResendCountdown();
                } else {
                    canResend = true;
                    binding.btnResend.setEnabled(true);
                    Toast.makeText(OtpVerificationActivity.this,
                            ApiClient.parseErrorMessage(response, "Không thể gửi lại mã"), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<Void>> call, @NonNull Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                canResend = true;
                binding.btnResend.setEnabled(true);
                Toast.makeText(OtpVerificationActivity.this,
                        "Lỗi kết nối: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void appendDigit(String digit) {
        if (otpBuilder.length() < 6) {
            int currentIndex = otpBuilder.length();
            otpBuilder.append(digit);
            updateDisplay();
            AnimationHelper.vibrateLight(otpBoxes[currentIndex]);
            AnimationHelper.bounceView(otpBoxes[currentIndex]);
        }
    }

    private void removeLastDigit() {
        if (otpBuilder.length() > 0) {
            otpBuilder.deleteCharAt(otpBuilder.length() - 1);
            updateDisplay();
            AnimationHelper.vibrateLight(binding.btnKeyBackspace);
        }
    }

    private void updateDisplay() {
        for (int i = 0; i < 6; i++) {
            if (i < otpBuilder.length()) {
                otpBoxes[i].setText(String.valueOf(otpBuilder.charAt(i)));
                otpBoxes[i].setBackgroundResource(R.drawable.bg_card_rounded);
            } else if (i == otpBuilder.length()) {
                otpBoxes[i].setText("");
                otpBoxes[i].setBackgroundResource(R.drawable.bg_button_outline_neon);
            } else {
                otpBoxes[i].setText("");
                otpBoxes[i].setBackgroundResource(R.drawable.bg_card_rounded);
            }
        }
    }

    private void handleVerificationSuccess() {
        if (otpBuilder.length() != 6) {
            AnimationHelper.shakeError(binding.otpContainer);
            Toast.makeText(this, "Vui lòng nhập đủ 6 chữ số OTP", Toast.LENGTH_SHORT).show();
            return;
        }

        if ("REGISTER".equals(flowType)) {
            AuthSuccessDialog dialog = new AuthSuccessDialog(this, userName, phoneNumber);
            dialog.show();
            return;
        }

        String otp = otpBuilder.toString();
        setLoading(true);
        authApiService.verifyOtp(new VerifyOtpRequest(email, otp))
                .enqueue(new Callback<ApiResponse<VerifyOtpResponse>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<VerifyOtpResponse>> call,
                                           @NonNull Response<ApiResponse<VerifyOtpResponse>> response) {
                        if (isFinishing() || isDestroyed()) return;
                        setLoading(false);

                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            VerifyOtpResponse data = response.body().getData();
                            if (data != null && data.getResetToken() != null && !data.getResetToken().isEmpty()) {
                                Intent intent = new Intent(OtpVerificationActivity.this, ResetPasswordActivity.class);
                                intent.putExtra("RESET_TOKEN", data.getResetToken());
                                intent.putExtra("EMAIL", email);
                                startActivity(intent);
                                finish();
                                return;
                            }
                        }

                        AnimationHelper.shakeError(binding.otpContainer);
                        String err = ApiClient.parseErrorMessage(response, "Mã xác thực không đúng hoặc đã hết hạn");
                        Toast.makeText(OtpVerificationActivity.this, err, Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<VerifyOtpResponse>> call, @NonNull Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        setLoading(false);
                        AnimationHelper.shakeError(binding.otpContainer);
                        Toast.makeText(OtpVerificationActivity.this,
                                "Không thể kết nối máy chủ: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void setLoading(boolean loading) {
        binding.btnConfirm.setEnabled(!loading);
        binding.btnConfirm.setAlpha(loading ? 0.7f : 1.0f);
        binding.btnConfirm.setText(loading ? "Đang xác thực..." : "Xác nhận");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (resendTimer != null) {
            resendTimer.cancel();
        }
    }
}
