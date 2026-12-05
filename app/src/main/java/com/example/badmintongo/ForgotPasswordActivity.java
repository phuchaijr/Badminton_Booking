package com.example.badmintongo;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.example.badmintongo.databinding.ActivityForgotPasswordBinding;
import com.example.badmintongo.network.ApiClient;
import com.example.badmintongo.network.AuthApiService;
import com.example.badmintongo.network.model.ApiResponse;
import com.example.badmintongo.network.model.ForgotPasswordRequest;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ForgotPasswordActivity extends AppCompatActivity {
    private ActivityForgotPasswordBinding binding;
    private AuthApiService authApiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityForgotPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SystemBarHelper.setupEdgeToEdgeScrollable(this, binding.getRoot());
        AnimationHelper.applyPressEffect(binding.btnSendCode);

        authApiService = ApiClient.getClient(this).create(AuthApiService.class);

        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnSendCode.setOnClickListener(v -> {
            String email = binding.edtAccount.getText().toString().trim();
            if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                AnimationHelper.shakeError(binding.boxAccount);
                Toast.makeText(this, "Vui lòng nhập email đã đăng ký", Toast.LENGTH_SHORT).show();
                return;
            }
            sendOtpToEmail(email);
        });
    }

    private void sendOtpToEmail(String email) {
        setLoading(true);
        authApiService.forgotPassword(new ForgotPasswordRequest(email)).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Void>> call,
                                   @NonNull Response<ApiResponse<Void>> response) {
                if (isFinishing() || isDestroyed()) return;
                setLoading(false);

                if (response.isSuccessful() && response.body() != null) {
                    String msg = response.body().getMessage();
                    Toast.makeText(ForgotPasswordActivity.this,
                            msg != null ? msg : "Mã xác thực đã được gửi tới email", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(ForgotPasswordActivity.this, OtpVerificationActivity.class);
                    intent.putExtra("FLOW_TYPE", "FORGOT_PASSWORD");
                    intent.putExtra("EMAIL", email);
                    intent.putExtra("PHONE_NUMBER", email);
                    intent.putExtra("TARGET_ACCOUNT", email);
                    startActivity(intent);
                    return;
                }

                AnimationHelper.shakeError(binding.btnSendCode);
                String err = ApiClient.parseErrorMessage(response, "Không thể gửi mã xác thực");
                Toast.makeText(ForgotPasswordActivity.this, err, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<Void>> call, @NonNull Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                setLoading(false);
                AnimationHelper.shakeError(binding.btnSendCode);
                Toast.makeText(ForgotPasswordActivity.this,
                        "Không thể kết nối máy chủ: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        binding.btnSendCode.setEnabled(!loading);
        binding.btnSendCode.setAlpha(loading ? 0.7f : 1.0f);
        binding.btnSendCode.setText(loading ? "Đang gửi mã..." : "Gửi mã xác minh");
    }
}
