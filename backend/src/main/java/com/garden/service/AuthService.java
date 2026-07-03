package com.garden.service;

import com.garden.entity.dto.LoginRequest;
import com.garden.entity.dto.RegisterRequest;

import java.util.Map;

public interface AuthService {

    void register(RegisterRequest request);

    Map<String, String> login(LoginRequest request);

    Map<String, String> refresh(String refreshToken);

    Map<String, Object> getCurrentUser();
}
