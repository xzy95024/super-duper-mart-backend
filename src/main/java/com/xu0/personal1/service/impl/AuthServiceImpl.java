package com.xu0.personal1.service.impl;

import com.xu0.personal1.config.JwtUtil;
import com.xu0.personal1.dao.UserDao;
import com.xu0.personal1.domain.User;
import com.xu0.personal1.dto.LoginRequest;
import com.xu0.personal1.dto.LoginResponse;
import com.xu0.personal1.exception.InvalidCredentialsException;
import com.xu0.personal1.service.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(UserDao userDao, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        User u = userDao.findByUsername(request.getUsername());
        if (u == null) {
            throw new InvalidCredentialsException();
        }

        if (!passwordEncoder.matches(request.getPassword(), u.getPassword())) {
            throw new InvalidCredentialsException();
        }

        String role = (u.getRole() != null && u.getRole() == 1) ? "ROLE_ADMIN" : "ROLE_USER";
        String token = jwtUtil.generateToken(u.getUsername(), role);

        return new LoginResponse(token, role);
    }
}
