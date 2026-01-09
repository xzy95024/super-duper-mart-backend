package com.xu0.personal1.controller;

import com.xu0.personal1.dao.UserDao;
import com.xu0.personal1.domain.User;
import com.xu0.personal1.dto.SignupRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class SignupController {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    public SignupController(UserDao userDao, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Map<String, Object> signup(@Valid @RequestBody SignupRequest request) {


        if (userDao.existsByUsername(request.getUsername())) {
            throw new IllegalArgumentException("Username already exists.");
        }


        if (userDao.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already exists.");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setRole(0);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        userDao.save(user);

        return Map.of(
                "userId", user.getUserId(),
                "created", true
        );
    }
}
