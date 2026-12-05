package com.example.badmintongo;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.badmintongo.databinding.FragmentMyScheduleBinding;

public class MyScheduleFragment extends Fragment {

    private FragmentMyScheduleBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMyScheduleBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnShareSchedule.setOnClickListener(v -> {
            Intent sendIntent = new Intent();
            sendIntent.setAction(Intent.ACTION_SEND);
            sendIntent.putExtra(Intent.EXTRA_TEXT, "Tớ đã đặt sân BADMINTONGO • Sân 6 vào T7 04/07 (19:00 - 20:30). Nhớ đến đúng giờ nhé!");
            sendIntent.setType("text/plain");
            startActivity(Intent.createChooser(sendIntent, "Chia sẻ lịch sân"));
        });

        AnimationHelper.startQrScanAnimation(binding.viewQrScanLine, 136);
        AnimationHelper.applyPressEffect(binding.btnShareSchedule);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}