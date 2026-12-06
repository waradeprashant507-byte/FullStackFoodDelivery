package com.data.dto;

import com.data.model.OrderStatus;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusRequest {

	@NotNull(message = "Status is required")
	private OrderStatus status;
}
