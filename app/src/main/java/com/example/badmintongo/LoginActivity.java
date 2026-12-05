package com.example.badmintongo;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.util.Patterns;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.example.badmintongo.databinding.ActivityLoginBinding;
import com.example.badmintongo.network.ApiClient;
import com.example.badmintongo.network.AuthApiService;
import com.example.badmintongo.network.SessionManager;
import com.example.badmintongo.network.model.ApiResponse;
import com.example.badmintongo.network.model.LoginRequest;
import com.example.badmintongo.network.model.LoginResponse;
import com.example.badmintongo.network.model.UserResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private SessionManager sessionManager;
    private AuthApiService authApiService;
    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SystemBarHelper.setupEdgeToEdgeScrollable(this, binding.getRoot());
        AnimationHelper.startFloatingAnimation(binding.ivShuttlecock);
        AnimationHelper.applyPressEffect(binding.btnLogin, binding.btnRegister, binding.btnGoogle);

        sessionManager = new SessionManager(this);
        authApiService = ApiClient.getClient(this).create(AuthApiService.class);

        if (sessionManager.isLoggedIn() && sessionManager.isRememberMe()) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
            return;
        }

        String savedEmail = sessionManager.getUserEmail();
        if (!savedEmail.isEmpty()) {
            binding.edtAccount.setText(savedEmail);
        }

        highlightHeroTitle();

        binding.ivTogglePassword.setOnClickListener(v -> togglePasswordVisibility());

        binding.tvForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
        });

        binding.btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        binding.btnLogin.setOnClickListener(v -> performLogin());

        binding.btnGoogle.setOnClickListener(v ->
                Toast.makeText(this, "Tính năng Google Sign-In đang được phát triển", Toast.LENGTH_SHORT).show());
    }

    private void performLogin() {
        String email = binding.edtAccount.getText().toString().trim();
        String password = binding.edtPassword.getText().toString();

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            AnimationHelper.shakeError(binding.boxAccount);
            Toast.makeText(this, "Vui lòng nhập email hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.isEmpty()) {
            AnimationHelper.shakeError(binding.boxPassword);
            Toast.makeText(this, "Vui lòng nhập mật khẩu", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);
        authApiService.login(new LoginRequest(email, password)).enqueue(new Callback<ApiResponse<LoginResponse>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<LoginResponse>> call,
                                   @NonNull Response<ApiResponse<LoginResponse>> response) {
                if (isFinishing() || isDestroyed()) return;
                setLoading(false);

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    LoginResponse data = response.body().getData();
                    if (data != null && data.getAccessToken() != null && !data.getAccessToken().isEmpty()) {
                        UserResponse user = data.getUser();
                        Long userId = user != null ? user.getId() : null;
                        String name = user != null ? user.getFullName() : "Người chơi";
                        String userEmail = user != null ? user.getEmail() : email;
                        String phone = user != null ? user.getPhone() : "";
                        String role = user != null ? user.getRole() : "USER";

                        sessionManager.setRememberMe(binding.cbRemember.isChecked());
                        sessionManager.saveAuthSession(data.getAccessToken(), userId, name, userEmail, phone, role);
                        ApiClient.resetClient();

                        Toast.makeText(LoginActivity.this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                        return;
                    }
                }

                AnimationHelper.shakeError(binding.btnLogin);
                String err = ApiClient.parseErrorMessage(response, "Email hoặc mật khẩu không đúng");
                Toast.makeText(LoginActivity.this, err, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<LoginResponse>> call, @NonNull Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                setLoading(false);
                AnimationHelper.shakeError(binding.btnLogin);
                Toast.makeText(LoginActivity.this,
                        "Không thể kết nối máy chủ: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        binding.btnLogin.setEnabled(!loading);
        binding.btnLogin.setAlpha(loading ? 0.7f : 1.0f);
        binding.btnLogin.setText(loading ? "Đang đăng nhập..." : "Đăng nhập");
    }

    private void highlightHeroTitle() {
        String fullText = "Đặt sân cầu lông,\nnhanh gọn trong 3\nchạm";
        SpannableString spannable = new SpannableString(fullText);

        int start = fullText.indexOf("3");
        if (start != -1) {
            spannable.setSpan(
                    new ForegroundColorSpan(Color.parseColor("#CCFF00")),
                    start,
                    fullText.length(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            );
        }
        binding.tvHeroTitle.setText(spannable);
    }

    private void togglePasswordVisibility() {
        if (isPasswordVisible) {
            binding.edtPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
            binding.ivTogglePassword.setAlpha(0.6f);
        } else {
            binding.edtPassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
            binding.ivTogglePassword.setAlpha(1.0f);
        }
        isPasswordVisible = !isPasswordVisible;
        binding.edtPassword.setSelection(binding.edtPassword.getText().length());
    }
}
