package com.data.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequest {

	@NotBlank(message = "Delivery address is required")
	private String address;

	@NotBlank(message = "Phone is required")
	@Pattern(regexp = "^[0-9]{10}$", message = "Phone must be 10 digits")
	private String phone;

	@NotNull(message = "Restaurant is required")
	private Long restaurantId;

	// optional: pin dropped on the map at checkout
	@DecimalMin(value = "-90.0", message = "Invalid latitude")
	@DecimalMax(value = "90.0", message = "Invalid latitude")
	private Double latitude;

	@DecimalMin(value = "-180.0", message = "Invalid longitude")
	@DecimalMax(value = "180.0", message = "Invalid longitude")
	private Double longitude;

	// COD (default) or ONLINE
	@Pattern(regexp = "^(COD|ONLINE)?$", message = "Payment method must be COD or ONLINE")
	private String paymentMethod;

	@NotEmpty(message = "Order must contain at least one item")
	@Valid
	private List<OrderItemRequest> items;
}
