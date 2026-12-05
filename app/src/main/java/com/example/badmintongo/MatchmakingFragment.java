package com.example.badmintongo;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.badmintongo.databinding.FragmentMatchmakingBinding;

public class MatchmakingFragment extends Fragment {

    private FragmentMatchmakingBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentMatchmakingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnJoinMatch1.setOnClickListener(v -> {
            JoinMatchDialog dialog = new JoinMatchDialog(
                    requireContext(),
                    "Trận của Linh Nguyễn",
                    "BADMINTONGO • Sân 8",
                    "T7, 04/07/2026",
                    "18:00–20:00",
                    "90.000đ",
                    () -> {
                        if (getActivity() instanceof MainActivity) {
                            ((MainActivity) getActivity()).navigateToSchedule();
                        }
                    }
            );
            dialog.show();
        });

        binding.btnJoinMatch2.setOnClickListener(v -> {
            JoinMatchDialog dialog = new JoinMatchDialog(
                    requireContext(),
                    "Trận của Hoàng Nam",
                    "BADMINTONGO • Sân 5",
                    "T7, 04/07/2026",
                    "20:30–22:00",
                    "65.000đ",
                    () -> {
                        if (getActivity() instanceof MainActivity) {
                            ((MainActivity) getActivity()).navigateToSchedule();
                        }
                    }
            );
            dialog.show();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}