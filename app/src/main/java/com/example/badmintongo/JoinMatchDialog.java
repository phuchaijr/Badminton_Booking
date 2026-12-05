package com.example.badmintongo;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Toast;
import androidx.annotation.NonNull;
import com.example.badmintongo.databinding.DialogJoinMatchBinding;

public class JoinMatchDialog extends Dialog {

    private final String hostName;
    private final String court;
    private final String date;
    private final String time;
    private final String price;
    private final OnJoinSuccessListener listener;

    public interface OnJoinSuccessListener {
        void onSuccess();
    }

    public JoinMatchDialog(@NonNull Context context, String hostName, String court,
                           String date, String time, String price, OnJoinSuccessListener listener) {
        super(context);
        this.hostName = hostName;
        this.court = court;
        this.date = date;
        this.time = time;
        this.price = price;
        this.listener = listener;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);

        DialogJoinMatchBinding binding = DialogJoinMatchBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (getWindow() != null) {
            getWindow().getAttributes().windowAnimations = R.style.SmashDialogAnimation;
            getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int width = (int) (getContext().getResources().getDisplayMetrics().widthPixels * 0.88);
            getWindow().setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        binding.tvHostName.setText(hostName);
        binding.tvCourtValue.setText(court);
        binding.tvDateValue.setText(date);
        binding.tvTimeValue.setText(time);
        binding.tvPriceValue.setText(price);

        binding.btnClose.setOnClickListener(v -> dismiss());
        binding.btnLater.setOnClickListener(v -> dismiss());

        binding.btnConfirmJoin.setOnClickListener(v -> {
            dismiss();
            Toast.makeText(getContext(), "Đã đăng ký tham gia thành công!", Toast.LENGTH_SHORT).show();
            if (listener != null) {
                listener.onSuccess();
            }
        });
    }
}