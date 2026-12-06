package com.data.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.data.dto.AddressRequest;
import com.data.model.User;
import com.data.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService service;

    @PutMapping("/me/address")
    public ResponseEntity<?> save_address(@Valid @RequestBody AddressRequest req, Authentication auth) {
        User user = service.save_address(auth.getName(), req.address(), req.phone());
        if (user == null) {
            return new ResponseEntity<>(Map.of("message", "User not found"), HttpStatus.NOT_FOUND);
        }
        return ResponseEntity.ok(Map.of(
                "address", user.getAddress() == null ? "" : user.getAddress(),
                "phone", user.getPhone() == null ? "" : user.getPhone()));
    }
}
