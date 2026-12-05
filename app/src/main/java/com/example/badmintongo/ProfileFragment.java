package com.example.badmintongo;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.badmintongo.databinding.FragmentProfileBinding;
import com.example.badmintongo.network.ApiClient;
import com.example.badmintongo.network.AuthApiService;
import com.example.badmintongo.network.SessionManager;
import com.example.badmintongo.network.model.ApiResponse;
import com.example.badmintongo.network.model.UserResponse;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private SessionManager sessionManager;
    private AuthApiService authApiService;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        authApiService = ApiClient.getClient(requireContext()).create(AuthApiService.class);

        renderProfileFromSession();
        syncCurrentUserFromApi();

        binding.menuWallet.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), OrderHistoryActivity.class);
            startActivity(intent);
        });

        binding.menuFavoriteCourts.setOnClickListener(v ->
                Toast.makeText(getContext(), "Danh sách sân yêu thích: BADMINTONGO • Quận 7", Toast.LENGTH_SHORT).show());

        binding.menuNotifications.setOnClickListener(v ->
                Toast.makeText(getContext(), "Không có thông báo mới", Toast.LENGTH_SHORT).show());

        binding.menuSettings.setOnClickListener(v -> showAccountDialog());

        binding.menuSupport.setOnClickListener(v -> {
            Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:19001234"));
            startActivity(dialIntent);
        });

        binding.btnEditProfile.setOnClickListener(v -> showAccountDialog());

        AnimationHelper.applyPressEffect(binding.btnLogout);
        binding.btnLogout.setOnClickListener(v -> confirmLogout());
    }

    private void renderProfileFromSession() {
        if (binding == null || sessionManager == null) return;
        binding.tvProfileName.setText(sessionManager.getUserName());
        String phone = sessionManager.getUserPhone();
        String email = sessionManager.getUserEmail();
        if (!phone.isEmpty() && !email.isEmpty()) {
            binding.tvProfilePhone.setText(phone + " • " + email);
        } else if (!phone.isEmpty()) {
            binding.tvProfilePhone.setText(phone);
        } else if (!email.isEmpty()) {
            binding.tvProfilePhone.setText(email);
        }
    }

    private void syncCurrentUserFromApi() {
        if (!sessionManager.isLoggedIn()) return;
        authApiService.getCurrentUser().enqueue(new Callback<ApiResponse<UserResponse>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<UserResponse>> call,
                                   @NonNull Response<ApiResponse<UserResponse>> response) {
                if (!isAdded() || binding == null) return;
                if (response.isSuccessful() && response.body() != null
                        && response.body().isSuccess() && response.body().getData() != null) {
                    UserResponse user = response.body().getData();
                    sessionManager.updateUserProfile(
                            user.getId(),
                            user.getFullName(),
                            user.getEmail(),
                            user.getPhone(),
                            user.getRole()
                    );
                    renderProfileFromSession();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<UserResponse>> call, @NonNull Throwable t) {
            }
        });
    }

    private void showAccountDialog() {
        if (getContext() == null) return;
        String info = "Họ tên: " + sessionManager.getUserName()
                + "\nEmail: " + (sessionManager.getUserEmail().isEmpty() ? "(chưa cập nhật)" : sessionManager.getUserEmail())
                + "\nSĐT: " + (sessionManager.getUserPhone().isEmpty() ? "(chưa cập nhật)" : sessionManager.getUserPhone())
                + "\nVai trò: " + sessionManager.getUserRole()
                + "\nAPI Server: " + ApiClient.BASE_URL;

        new AlertDialog.Builder(getContext())
                .setTitle("Tài khoản BadmintonGo")
                .setMessage(info)
                .setPositiveButton("Đăng xuất", (dialog, which) -> performLogout())
                .setNegativeButton("Đóng", null)
                .show();
    }

    private void confirmLogout() {
        if (getContext() == null) return;
        new AlertDialog.Builder(getContext())
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc chắn muốn đăng xuất khỏi tài khoản?")
                .setPositiveButton("Đăng xuất", (dialog, which) -> performLogout())
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void performLogout() {
        if (binding == null) return;
        binding.btnLogout.setEnabled(false);
        binding.btnLogout.setAlpha(0.7f);
        binding.btnLogout.setText("Đang đăng xuất...");

        if (!sessionManager.isLoggedIn()) {
            clearLocalSessionAndNavigate("Đã đăng xuất");
            return;
        }

        authApiService.logout().enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Void>> call,
                                   @NonNull Response<ApiResponse<Void>> response) {
                if (!isAdded()) return;
                String msg = (response.isSuccessful() && response.body() != null && response.body().getMessage() != null)
                        ? response.body().getMessage()
                        : "Đăng xuất thành công";
                clearLocalSessionAndNavigate(msg);
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<Void>> call, @NonNull Throwable t) {
                if (!isAdded()) return;
                clearLocalSessionAndNavigate("Đã đăng xuất");
            }
        });
    }

    private void clearLocalSessionAndNavigate(String toastMessage) {
        sessionManager.clearSession();
        ApiClient.resetClient();
        if (getContext() == null) return;
        Toast.makeText(getContext(), toastMessage, Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(getContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        if (getActivity() != null) {
            getActivity().finish();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
