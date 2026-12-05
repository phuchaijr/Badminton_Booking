package com.example.badmintongo;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.badmintongo.databinding.ActivityCartBinding;

public class CartActivity extends AppCompatActivity {

    private ActivityCartBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCartBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SystemBarHelper.setupEdgeToEdgeWithBottomBar(this, binding.headerCart, binding.bottomConfirmBar);
        AnimationHelper.applyPressEffect(binding.btnConfirmOrder);

        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnConfirmOrder.setOnClickListener(v -> {
            Toast.makeText(this, "Đã gửi đơn hàng đến quầy phục vụ Sân 6!", Toast.LENGTH_LONG).show();
            finish();
        });
    }
}