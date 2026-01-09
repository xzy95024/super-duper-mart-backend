package com.xu0.personal1.service;

import com.xu0.personal1.dto.LoginRequest;
import com.xu0.personal1.dto.LoginResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
}
