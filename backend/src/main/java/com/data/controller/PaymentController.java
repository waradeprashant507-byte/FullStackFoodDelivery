package com.data.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.data.dto.PaymentCreateRequest;
import com.data.dto.PaymentCreateResponse;
import com.data.dto.PaymentVerifyRequest;
import com.data.service.PaymentService;
import com.razorpay.RazorpayException;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

	@Autowired
	private PaymentService service;

	@PostMapping("/create")
	public PaymentCreateResponse create(@Valid @RequestBody PaymentCreateRequest req, Authentication auth)
			throws RazorpayException {
		return service.createPayment(auth.getName(), req.orderId());
	}

	@PostMapping("/verify")
	public Map<String, String> verify(@Valid @RequestBody PaymentVerifyRequest req, Authentication auth)
			throws RazorpayException {
		service.verifyAndMarkPaid(auth.getName(), req);
		return Map.of("message", "Payment verified");
	}
}
