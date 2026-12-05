package com.example.badmintongo;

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
import com.example.badmintongo.databinding.ActivityRegisterBinding;
import com.example.badmintongo.network.ApiClient;
import com.example.badmintongo.network.AuthApiService;
import com.example.badmintongo.network.model.ApiResponse;
import com.example.badmintongo.network.model.RegisterRequest;
import com.example.badmintongo.network.model.UserResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding binding;
    private AuthApiService authApiService;
    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SystemBarHelper.setupEdgeToEdgeScrollable(this, binding.getRoot());
        AnimationHelper.applyPressEffect(binding.btnContinueOtp);

        authApiService = ApiClient.getClient(this).create(AuthApiService.class);

        binding.btnBack.setOnClickListener(v -> finish());

        formatTermsAndConditions();

        binding.ivTogglePasswordReg.setOnClickListener(v -> {
            if (isPasswordVisible) {
                binding.edtPasswordReg.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                binding.ivTogglePasswordReg.setAlpha(0.6f);
            } else {
                binding.edtPasswordReg.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                binding.ivTogglePasswordReg.setAlpha(1.0f);
            }
            isPasswordVisible = !isPasswordVisible;
            binding.edtPasswordReg.setSelection(binding.edtPasswordReg.getText().length());
        });

        binding.btnContinueOtp.setOnClickListener(v -> performRegister());
    }

    private void performRegister() {
        String name = binding.edtFullName.getText().toString().trim();
        String rawPhone = binding.edtPhone.getText().toString().trim();
        String phone = rawPhone.replaceAll("[\\s\\-.]", "");
        String email = binding.edtEmail.getText().toString().trim();
        String password = binding.edtPasswordReg.getText().toString();

        if (name.isEmpty()) {
            AnimationHelper.shakeError(binding.boxFullName);
            Toast.makeText(this, "Vui lòng nhập họ và tên", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!phone.matches("^(0|\\+84)\\d{9}$")) {
            AnimationHelper.shakeError(binding.boxPhone);
            Toast.makeText(this, "Số điện thoại phải bắt đầu bằng 0 hoặc +84 và đủ 10 số", Toast.LENGTH_SHORT).show();
            return;
        }
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            AnimationHelper.shakeError(binding.boxEmail);
            Toast.makeText(this, "Vui lòng nhập email hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.length() < 8 || password.length() > 64 || !password.matches("^(?=.*[A-Za-z])(?=.*\\d).+$")) {
            AnimationHelper.shakeError(binding.boxPasswordReg);
            Toast.makeText(this, "Mật khẩu từ 8 đến 64 ký tự và phải có cả chữ và số", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);
        RegisterRequest request = new RegisterRequest(name, email, phone, password);
        authApiService.register(request).enqueue(new Callback<ApiResponse<UserResponse>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<UserResponse>> call,
                                   @NonNull Response<ApiResponse<UserResponse>> response) {
                if (isFinishing() || isDestroyed()) return;
                setLoading(false);

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    UserResponse user = response.body().getData();
                    String displayName = user != null && user.getFullName() != null ? user.getFullName() : name;
                    String displayContact = user != null && user.getPhone() != null ? user.getPhone() : phone;
                    AuthSuccessDialog dialog = new AuthSuccessDialog(RegisterActivity.this, displayName, displayContact);
                    dialog.show();
                    return;
                }

                AnimationHelper.shakeError(binding.btnContinueOtp);
                String err = ApiClient.parseErrorMessage(response, "Đăng ký không thành công");
                Toast.makeText(RegisterActivity.this, err, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<UserResponse>> call, @NonNull Throwable t) {
                if (isFinishing() || isDestroyed()) return;
                setLoading(false);
                AnimationHelper.shakeError(binding.btnContinueOtp);
                Toast.makeText(RegisterActivity.this,
                        "Không thể kết nối máy chủ: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean loading) {
        binding.btnContinueOtp.setEnabled(!loading);
        binding.btnContinueOtp.setAlpha(loading ? 0.7f : 1.0f);
        binding.btnContinueOtp.setText(loading ? "Đang tạo tài khoản..." : "Tiếp tục nhận OTP");
    }

    private void formatTermsAndConditions() {
        String text = "Bằng việc tiếp tục, bạn đồng ý với Điều khoản dịch vụ và Chính sách bảo mật của chúng tôi.";
        SpannableString spannable = new SpannableString(text);

        int startTerm = text.indexOf("Điều khoản dịch vụ");
        int endTerm = startTerm + "Điều khoản dịch vụ".length();

        int startPrivacy = text.indexOf("Chính sách bảo mật");
        int endPrivacy = startPrivacy + "Chính sách bảo mật".length();

        int neonColor = Color.parseColor("#CCFF00");

        if (startTerm != -1) {
            spannable.setSpan(new ForegroundColorSpan(neonColor), startTerm, endTerm, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        if (startPrivacy != -1) {
            spannable.setSpan(new ForegroundColorSpan(neonColor), startPrivacy, endPrivacy, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        binding.tvTerms.setText(spannable);
    }
}
