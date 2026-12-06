package com.data.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.data.service.UserService;


@Component
public class AdminSeeder implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Value("${admin.email:}")
    private String email;

    @Value("${admin.password:}")
    private String password;

    @Override
    public void run(String... args) {
        if (email.isBlank() || password.isBlank()) {
            return;
        }
        userService.create_admin_if_not_exists("Admin", email.trim().toLowerCase(), password);
    }
}
