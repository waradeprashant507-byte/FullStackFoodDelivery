package com.data.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemResponse {

	private Long menuItemId;
	private String name;
	private String imageUrl;
	private int quantity;
	private BigDecimal price; 
	private BigDecimal subtotal; 
}
