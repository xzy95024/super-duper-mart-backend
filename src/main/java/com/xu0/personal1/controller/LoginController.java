package com.xu0.personal1.controller;

import com.xu0.personal1.dto.LoginRequest;
import com.xu0.personal1.dto.LoginResponse;
import com.xu0.personal1.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
public class LoginController {

    private final AuthService authService;

    public LoginController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
