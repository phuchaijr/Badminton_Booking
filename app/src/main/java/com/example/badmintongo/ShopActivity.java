package com.example.badmintongo;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.badmintongo.databinding.ActivityShopBinding;

public class ShopActivity extends AppCompatActivity {

    private ActivityShopBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityShopBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SystemBarHelper.setupEdgeToEdgeWithBottomBar(this, binding.headerShop, binding.bottomCartBar);
        AnimationHelper.applyPressEffect(binding.btnViewCart);

        binding.btnBack.setOnClickListener(v -> finish());

        binding.btnViewCart.setOnClickListener(v -> {
            Intent intent = new Intent(ShopActivity.this, CartActivity.class);
            startActivity(intent);
        });
    }
}