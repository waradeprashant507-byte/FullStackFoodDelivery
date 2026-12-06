package com.data.dto;

import jakarta.validation.constraints.NotNull;

public record PaymentCreateRequest(@NotNull(message = "Order id is required") Long orderId) {
}
