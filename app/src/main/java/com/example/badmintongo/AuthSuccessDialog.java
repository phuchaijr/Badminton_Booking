package com.example.badmintongo;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.ViewGroup;
import android.view.Window;
import androidx.annotation.NonNull;
import com.example.badmintongo.databinding.DialogAuthSuccessBinding;

public class AuthSuccessDialog extends Dialog {

    private final String userName;
    private final String phoneNumber;

    public AuthSuccessDialog(@NonNull Context context, String userName, String phoneNumber) {
        super(context);
        this.userName = (userName != null && !userName.isEmpty()) ? userName : "Minh Anh";
        this.phoneNumber = (phoneNumber != null && !phoneNumber.isEmpty()) ? phoneNumber : "090 123 4567";
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);

        DialogAuthSuccessBinding binding = DialogAuthSuccessBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (getWindow() != null) {
            getWindow().getAttributes().windowAnimations = R.style.SmashDialogAnimation;
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = (int) (getContext().getResources().getDisplayMetrics().widthPixels * 0.88);
            getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        setCancelable(false);

        binding.tvWelcomeUser.setText("Chào mừng " + userName + " đến với sân chơi.");
        binding.tvVerifiedPhoneNumber.setText(phoneNumber);

        binding.btnGoLogin.setOnClickListener(v -> navigateToLogin());
        binding.btnClose.setOnClickListener(v -> navigateToLogin());
    }

    private void navigateToLogin() {
        dismiss();
        Intent intent = new Intent(getContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        getContext().startActivity(intent);
    }
}