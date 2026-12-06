package com.data.dto;

import java.util.List;

// menu is filled only by GET /api/restaurants/{id}
public record RestaurantResponse(Long id, String name, String image, String cuisine, Double rating,
		Integer etaMinutes, String address, Double latitude, Double longitude,
		List<Long> categoryIds, List<MenuItemResponse> menu) {
}
