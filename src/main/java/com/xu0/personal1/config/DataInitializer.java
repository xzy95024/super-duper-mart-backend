package com.xu0.personal1.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;

@Component
public class DataInitializer implements CommandLineRunner {

    private final SeedService seedService;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(SeedService seedService, PasswordEncoder passwordEncoder) {
        this.seedService = seedService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedService.seed(passwordEncoder::encode);
    }
}
