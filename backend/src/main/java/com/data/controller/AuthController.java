package com.data.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.data.dto.AuthResponse;
import com.data.dto.LoginRequest;
import com.data.dto.RegisterRequest;
import com.data.exception.UserAlreadyExistException;
import com.data.model.User;
import com.data.security.JwtUtil;
import com.data.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService service;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        if (service.email_exists(req.getEmail())) {
            throw new UserAlreadyExistException("Email is already registered");
        }

        User user = new User();
        user.setName(req.getName());
        user.setEmail(req.getEmail());
        user.setPhone(req.getPhone() == null || req.getPhone().isBlank() ? null : req.getPhone());
        user.setPassword(req.getPassword()); 

        if (!service.add_user(user)) {
            throw new IllegalArgumentException("Could not register. Check your details.");
        }

        User saved = service.get_user_by_email(req.getEmail());
        return new ResponseEntity<>(toAuthResponse(saved), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        User user = service.get_user_by_email(req.getEmail());

  
        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            return new ResponseEntity<>(Map.of("message", "Invalid email or password"), HttpStatus.UNAUTHORIZED);
        }
        return ResponseEntity.ok(toAuthResponse(user));
    }

    private AuthResponse toAuthResponse(User u) {
        return AuthResponse.builder()
                .token(jwtUtil.generateToken(u.getEmail(), u.getRole().name()))
                .id(u.getId())
                .name(u.getName())
                .email(u.getEmail())
                .role(u.getRole())
                .build();
    }
}
