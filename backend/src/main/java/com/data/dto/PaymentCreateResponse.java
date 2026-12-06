package com.data.dto;

public record PaymentCreateResponse(String razorpayOrderId, long amount, String currency, String keyId) {
}
