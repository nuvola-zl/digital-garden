package com.garden.service.impl;

import com.garden.entity.dto.LoginRequest;
import com.garden.entity.dto.RegisterRequest;
import com.garden.entity.relational.User;
import com.garden.exception.BusinessException;
import com.garden.repository.relational.UserRepository;
import com.garden.security.JwtUtil;
import com.garden.security.SecurityUtil;
import com.garden.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("用户名已存在");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("邮箱已存在");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        userRepository.save(user);
    }

    @Override
    public Map<String, String> login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException("用户不存在"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException("密码错误");
        }
        return tokens(user.getId());
    }

    @Override
    public Map<String, String> refresh(String refreshToken) {
        UUID userId = jwtUtil.parseRefreshToken(refreshToken);
        return tokens(userId);
    }

    @Override
    public Map<String, Object> getCurrentUser() {
        UUID userId = SecurityUtil.getCurrentUserId();
        User user = userRepository.findById(userId).orElseThrow(() -> new BusinessException("用户不存在"));
        return Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "email", user.getEmail(),
                "avatarUrl", user.getAvatarUrl() != null ? user.getAvatarUrl() : "",
                "createdAt", user.getCreatedAt()
        );
    }

    private Map<String, String> tokens(UUID userId) {
        return Map.of(
                "accessToken", jwtUtil.generateAccessToken(userId),
                "refreshToken", jwtUtil.generateRefreshToken(userId),
                "tokenType", "Bearer"
        );
    }
}
