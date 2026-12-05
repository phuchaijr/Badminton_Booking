package com.phuchai.badmintonbooking.auth.service;

import com.phuchai.badmintonbooking.auth.dto.UserResponse;
import com.phuchai.badmintonbooking.auth.entity.Role;
import com.phuchai.badmintonbooking.auth.entity.User;
import com.phuchai.badmintonbooking.auth.repository.UserRepository;
import com.phuchai.badmintonbooking.exception.BadRequestException;
import com.phuchai.badmintonbooking.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserAdminService {

    private final UserRepository userRepository;
    
    @Transactional
    public UserResponse updateRole(String adminEmail, Long userId, Role newRole) {
        User target = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

        if (target.getEmail().equalsIgnoreCase(adminEmail)) {
            throw new BadRequestException("Không thể tự đổi vai trò của chính mình");
        }

        target.changeRole(newRole);
        return UserResponse.from(target);
    }
}
