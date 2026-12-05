package com.example.badmintongo;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.example.badmintongo.databinding.ActivityResetPasswordBinding;
import com.example.badmintongo.network.ApiClient;
import com.example.badmintongo.network.AuthApiService;
import com.example.badmintongo.network.model.ApiResponse;
import com.example.badmintongo.network.model.ResetPasswordRequest;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ResetPasswordActivity extends AppCompatActivity {
    private ActivityResetPasswordBinding binding;
    private AuthApiService authApiService;
    private boolean isNewPassVisible = false;
    private boolean isConfirmPassVisible = false;
    private String resetToken = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityResetPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SystemBarHelper.setupEdgeToEdgeScrollable(this, binding.getRoot());
        AnimationHelper.applyPressEffect(binding.btnResetPassword);

        authApiService = ApiClient.getClient(this).create(AuthApiService.class);
        if (getIntent() != null && getIntent().hasExtra("RESET_TOKEN")) {
            resetToken = getIntent().getStringExtra("RESET_TOKEN");
        }

        binding.btnBack.setOnClickListener(v -> finish());

        binding.ivEyeNewPass.setOnClickListener(v -> {
            isNewPassVisible = !isNewPassVisible;
            binding.edtNewPass.setInputType(isNewPassVisible ?
                    InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD :
                    (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD));
            binding.edtNewPass.setSelection(binding.edtNewPass.getText().length());
        });

        binding.ivEyeConfirmPass.setOnClickListener(v -> {
            isConfirmPassVisible = !isConfirmPassVisible;
            binding.edtConfirmPass.setInputType(isConfirmPassVisible ?
                    InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD :
                    (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD));
            binding.edtConfirmPass.setSelection(binding.edtConfirmPass.getText().length());
        });

        binding.btnResetPassword.setOnClickListener(v -> performResetPassword());
    }

    private void performResetPassword() {
        String p1 = binding.edtNewPass.getText().toString();
        String p2 = binding.edtConfirmPass.getText().toString();

        if (resetToken == null || resetToken.trim().isEmpty()) {
            Toast.makeText(this, "Phiên đặt lại mật khẩu không hợp lệ", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        if (p1.isEmpty() || p2.isEmpty()) {
            AnimationHelper.shakeError(binding.btnResetPassword);
            Toast.makeText(this, "Vui lòng nhập đầy đủ mật khẩu", Toast.LENGTH_SHORT).show();
            return;
        }
        if (p1.length() < 8 || p1.length() > 64 || !p1.matches("^(?=.*[A-Za-z])(?=.*\\d).+$")) {
            AnimationHelper.shakeError(binding.boxNewPass);
            Toast.makeText(this, "Mật khẩu mới từ 8-64 ký tự, gồm cả chữ và số", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!p1.equals(p2)) {
            AnimationHelper.shakeError(binding.boxConfirmPass);
            Toast.makeText(this, "Mật khẩu xác nhận không trùng khớp", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);
        authApiService.resetPassword(new ResetPasswordRequest(resetToken, p1, p2))
                .enqueue(new Callback<ApiResponse<Void>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<Void>> call,
                                           @NonNull Response<ApiResponse<Void>> response) {
                        if (isFinishing() || isDestroyed()) return;
                        setLoading(false);

                        if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                            Toast.makeText(ResetPasswordActivity.this,
                                    "Đặt lại mật khẩu thành công! Vui lòng đăng nhập lại", Toast.LENGTH_LONG).show();
                            Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                            finish();
                            return;
                        }

                        AnimationHelper.shakeError(binding.btnResetPassword);
                        String err = ApiClient.parseErrorMessage(response, "Không thể đặt lại mật khẩu");
                        Toast.makeText(ResetPasswordActivity.this, err, Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<Void>> call, @NonNull Throwable t) {
                        if (isFinishing() || isDestroyed()) return;
                        setLoading(false);
                        AnimationHelper.shakeError(binding.btnResetPassword);
                        Toast.makeText(ResetPasswordActivity.this,
                                "Không thể kết nối máy chủ: " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void setLoading(boolean loading) {
        binding.btnResetPassword.setEnabled(!loading);
        binding.btnResetPassword.setAlpha(loading ? 0.7f : 1.0f);
        binding.btnResetPassword.setText(loading ? "Đang cập nhật..." : "Xác nhận đổi mật khẩu");
    }
}
