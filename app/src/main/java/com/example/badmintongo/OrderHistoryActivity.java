package com.example.badmintongo;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.badmintongo.databinding.ActivityOrderHistoryBinding;

public class OrderHistoryActivity extends AppCompatActivity {
    private ActivityOrderHistoryBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SystemBarHelper.setupEdgeToEdgeScrollable(this, binding.getRoot());
        AnimationHelper.applyPressEffect(binding.btnReorder1, binding.btnReorder2);

        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnReorder1.setOnClickListener(v ->
                Toast.makeText(this, "Đã thêm các món vào giỏ hàng!", Toast.LENGTH_SHORT).show());
        binding.btnReorder2.setOnClickListener(v ->
                Toast.makeText(this, "Đã thêm các món vào giỏ hàng!", Toast.LENGTH_SHORT).show());
    }
}