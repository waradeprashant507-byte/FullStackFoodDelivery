package com.data.service;

import java.util.List;

import com.data.dto.OrderRequest;
import com.data.dto.OrderResponse;
import com.data.model.OrderStatus;

public interface OrderService {

	OrderResponse place_order(String email, OrderRequest request);

	List<OrderResponse> get_my_orders(String email);

	OrderResponse get_my_order_by_id(String email, int order_id);

	OrderResponse cancel_my_order(String email, int order_id);

	List<OrderResponse> get_all_orders(OrderStatus status);

	OrderResponse get_order_by_id(int order_id);

	OrderResponse update_order_status(int order_id, OrderStatus new_status);

	OrderResponse update_driver_location(int order_id, double latitude, double longitude);
}