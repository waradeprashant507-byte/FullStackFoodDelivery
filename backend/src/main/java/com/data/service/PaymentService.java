package com.data.service;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.data.dto.PaymentCreateResponse;
import com.data.dto.PaymentVerifyRequest;
import com.data.model.Order;
import com.data.model.OrderStatus;
import com.data.repository.OrderRepository;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;

@Service
public class PaymentService {

	@Value("${razorpay.api.key}")
	private String key_id;

	@Value("${razorpay.api.secret}")
	private String key_secret;

	@Autowired
	private OrderRepository orderRepo;

	// Amount always comes from the order in the database, never from the client
	@Transactional
	public PaymentCreateResponse createPayment(String email, Long orderId) throws RazorpayException {
		Order order = find_own_order(email, orderId);

		if (order.isPaid()) {
			throw new IllegalArgumentException("Order is already paid");
		}
		if (order.getStatus() == OrderStatus.CANCELLED) {
			throw new IllegalArgumentException("Cancelled order cannot be paid");
		}

		long paise = order.getTotalAmount().movePointRight(2).longValueExact(); // Razorpay uses paise

		RazorpayClient client = new RazorpayClient(key_id, key_secret);
		JSONObject request = new JSONObject();
		request.put("amount", paise);
		request.put("currency", "INR");
		request.put("receipt", "order_" + order.getId());

		com.razorpay.Order rp = client.orders.create(request);
		String rpId = rp.get("id");

		order.setRazorpayOrderId(rpId);
		orderRepo.save(order);

		return new PaymentCreateResponse(rpId, paise, "INR", key_id);
	}

	// Checks the signature Razorpay gave the browser, then marks the order as paid
	@Transactional
	public void verifyAndMarkPaid(String email, PaymentVerifyRequest r) throws RazorpayException {
		Order order = orderRepo.findByRazorpayOrderId(r.razorpayOrderId())
				.orElseThrow(() -> new IllegalArgumentException("Order not found"));

		if (!order.getUser().getEmail().equalsIgnoreCase(email)) {
			throw new IllegalArgumentException("Order not found");
		}

		JSONObject attrs = new JSONObject();
		attrs.put("razorpay_order_id", r.razorpayOrderId());
		attrs.put("razorpay_payment_id", r.razorpayPaymentId());
		attrs.put("razorpay_signature", r.razorpaySignature());

		if (!Utils.verifyPaymentSignature(attrs, key_secret)) {
			throw new IllegalArgumentException("Payment verification failed");
		}

		order.setPaid(true);
		order.setPaymentId(r.razorpayPaymentId());
		orderRepo.save(order);
	}

	private Order find_own_order(String email, Long orderId) {
		Order order = orderRepo.findById(orderId)
				.orElseThrow(() -> new IllegalArgumentException("Order not found"));
		if (!order.getUser().getEmail().equalsIgnoreCase(email)) {
			throw new IllegalArgumentException("Order not found");
		}
		return order;
	}
}
