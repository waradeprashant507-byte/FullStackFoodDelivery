package com.data.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

// body of PUT /api/users/me/address. Phone is optional (10 digits).
public record AddressRequest(
        @NotBlank(message = "Address is required") @Size(max = 300, message = "Address is too long") String address,
        @Pattern(regexp = "^([0-9]{10})?$", message = "Phone must be 10 digits") String phone) {
}
