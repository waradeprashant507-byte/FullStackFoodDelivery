package com.data.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.data.model.OrderStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

	private Long id;
	private Long userId;
	private String customerName;
	private BigDecimal totalAmount;
	private OrderStatus status;
	private String address;
	private String phone;
	private LocalDateTime createdAt;
	private List<OrderItemResponse> items;

	private Long restaurantId;
	private String restaurantName;
	private Double restaurantLat;
	private Double restaurantLng;

	private boolean paid;
	private String paymentMethod;
	private Double deliveryLat;
	private Double deliveryLng;
	private Double driverLat;
	private Double driverLng;
}
