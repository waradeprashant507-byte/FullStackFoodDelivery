package com.data.dto;

import com.data.model.Role;

// Safe view of a user for the admin panel (no password hash)
public record UserResponse(Long id, String name, String email, String phone, Role role) {
}
