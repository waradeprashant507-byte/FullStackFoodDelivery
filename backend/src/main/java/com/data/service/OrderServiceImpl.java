package com.data.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.data.dto.OrderItemRequest;
import com.data.dto.OrderItemResponse;
import com.data.dto.OrderRequest;
import com.data.dto.OrderResponse;
import com.data.model.MenuItem;
import com.data.model.Order;
import com.data.model.OrderItem;
import com.data.model.OrderStatus;
import com.data.model.Restaurant;
import com.data.model.User;
import com.data.repository.MenuItemRepository;
import com.data.repository.OrderRepository;
import com.data.repository.RestaurantRepository;


@Service
public class OrderServiceImpl implements OrderService {

	@Autowired
	private OrderRepository repo;

	@Autowired
	private MenuItemRepository menuItemRepo;

	@Autowired
	private RestaurantRepository restaurantRepo;

	@Autowired
	private UserService userService;

	@Override
	@Transactional
	public OrderResponse place_order(String email, OrderRequest request) {
		User user = userService.get_user_by_email(email);
		if (user == null) {
			throw new IllegalArgumentException("User not found");
		}

		Restaurant restaurant = restaurantRepo.findById(request.getRestaurantId())
				.filter(Restaurant::isActive)
				.orElseThrow(() -> new IllegalArgumentException("Restaurant not found or closed"));

		Order order = new Order();
		order.setUser(user);
		order.setRestaurant(restaurant);
		order.setAddress(request.getAddress().trim());
		order.setPhone(request.getPhone());
		order.setDeliveryLat(request.getLatitude());
		order.setDeliveryLng(request.getLongitude());
		order.setPaymentMethod("ONLINE".equals(request.getPaymentMethod()) ? "ONLINE" : "COD");

		BigDecimal total = BigDecimal.ZERO;

		for (OrderItemRequest line : request.getItems()) {
			if (line.getQuantity() < 1) {
				throw new IllegalArgumentException("Quantity must be at least 1");
			}

			Optional<MenuItem> id = menuItemRepo.findById(line.getMenuItemId());
			if (id.isEmpty()) {
				throw new IllegalArgumentException("Menu item not found with id: " + line.getMenuItemId());
			}

			MenuItem menu_item = id.get();
			if (!menu_item.isAvailable()) {
				throw new IllegalArgumentException(menu_item.getName() + " is currently not available");
			}

			// one order = one restaurant
			if (menu_item.getRestaurant() == null || !menu_item.getRestaurant().getId().equals(restaurant.getId())) {
				throw new IllegalArgumentException(menu_item.getName() + " is not sold by " + restaurant.getName());
			}

			// price is taken from the database, never from the client
			OrderItem order_item = new OrderItem();
			order_item.setMenuItem(menu_item);
			order_item.setQuantity(line.getQuantity());
			order_item.setPrice(menu_item.getPrice());
			order.addItem(order_item);

			total = total.add(menu_item.getPrice().multiply(BigDecimal.valueOf(line.getQuantity())));
		}

		order.setTotalAmount(total);
		Order saved = repo.save(order);
		return to_response(saved);
	}

	@Override
	@Transactional(readOnly = true)
	public List<OrderResponse> get_my_orders(String email) {
		User user = userService.get_user_by_email(email);
		if (user == null) {
			return null;
		}

		List<Order> list = repo.findByUserIdOrderByCreatedAtDesc(user.getId());
		if (list != null && !list.isEmpty()) {
			return list.stream().map(this::to_response).toList();
		} else {
			return null;
		}
	}

	@Override
	@Transactional(readOnly = true)
	public OrderResponse get_my_order_by_id(String email, int order_id) {
		Order order = find_own_order(email, order_id);
		if (order != null) {
			return to_response(order);
		} else {
			return null;
		}
	}

	// customer can cancel only while the order is still PENDING
	@Override
	@Transactional
	public OrderResponse cancel_my_order(String email, int order_id) {
		Order order = find_own_order(email, order_id);
		if (order == null) {
			return null;
		}
		if (order.getStatus() != OrderStatus.PENDING) {
			throw new IllegalArgumentException("Only pending orders can be cancelled");
		}
		order.setStatus(OrderStatus.CANCELLED);
		repo.save(order);
		return to_response(order);
	}

	// ---------------- admin ----------------

	// status can be null to get all orders
	@Override
	@Transactional(readOnly = true)
	public List<OrderResponse> get_all_orders(OrderStatus status) {
		List<Order> list;
		if (status == null) {
			list = repo.findAllByOrderByCreatedAtDesc();
		} else {
			list = repo.findByStatusOrderByCreatedAtDesc(status);
		}

		if (list != null && !list.isEmpty()) {
			return list.stream().map(this::to_response).toList();
		} else {
			return null;
		}
	}

	@Override
	@Transactional(readOnly = true)
	public OrderResponse get_order_by_id(int order_id) {
		Optional<Order> id = repo.findById((long) order_id);
		if (!id.isEmpty()) {
			return to_response(id.get());
		} else {
			return null;
		}
	}

	@Override
	@Transactional// multiple database application behave like single unit
	public OrderResponse update_order_status(int order_id, OrderStatus new_status) {
		Optional<Order> id = repo.findById((long) order_id);
		if (!id.isEmpty()) {
			Order order = id.get();

			// a finished order cannot be changed again
			if (order.getStatus() == OrderStatus.DELIVERED || order.getStatus() == OrderStatus.CANCELLED) {
				throw new IllegalArgumentException(
						"Order is already " + order.getStatus() + " and cannot be changed");
			}

			order.setStatus(new_status);
			repo.save(order);
			return to_response(order);
		} else {
			return null;
		}
	}

	// delivery partner shares a live position; customer sees it on the tracking map
	@Override
	@Transactional
	public OrderResponse update_driver_location(int order_id, double latitude, double longitude) {
		Optional<Order> id = repo.findById((long) order_id);
		if (id.isEmpty()) {
			return null;
		}
		Order order = id.get();
		if (order.getStatus() == OrderStatus.DELIVERED || order.getStatus() == OrderStatus.CANCELLED) {
			throw new IllegalArgumentException("Order is already " + order.getStatus());
		}
		order.setDriverLat(latitude);
		order.setDriverLng(longitude);
		repo.save(order);
		return to_response(order);
	}

	// ---------------- helpers ----------------

	// returns the order only if it belongs to this user, otherwise null
	private Order find_own_order(String email, int order_id) {
		Optional<Order> id = repo.findById((long) order_id);
		if (!id.isEmpty()) {
			Order order = id.get();
			if (order.getUser().getEmail().equalsIgnoreCase(email)) {
				return order;
			}
		}
		return null;
	}

	// converts Order entity into OrderResponse DTO (avoids the Order <-> OrderItem JSON loop)
	private OrderResponse to_response(Order order) {
		OrderResponse res = new OrderResponse();
		res.setId(order.getId());
		res.setUserId(order.getUser().getId());
		res.setCustomerName(order.getUser().getName());
		res.setTotalAmount(order.getTotalAmount());
		res.setStatus(order.getStatus());
		res.setAddress(order.getAddress());
		res.setPhone(order.getPhone());
		res.setCreatedAt(order.getCreatedAt());
		if (order.getRestaurant() != null) {
			res.setRestaurantId(order.getRestaurant().getId());
			res.setRestaurantName(order.getRestaurant().getName());
			res.setRestaurantLat(order.getRestaurant().getLatitude());
			res.setRestaurantLng(order.getRestaurant().getLongitude());
		}
		res.setPaid(order.isPaid());
		res.setPaymentMethod(order.getPaymentMethod());
		res.setDeliveryLat(order.getDeliveryLat());
		res.setDeliveryLng(order.getDeliveryLng());
		res.setDriverLat(order.getDriverLat());
		res.setDriverLng(order.getDriverLng());

		List<OrderItemResponse> items = order.getItems().stream().map(oi -> {
			OrderItemResponse r = new OrderItemResponse();
			r.setMenuItemId(oi.getMenuItem().getId());
			r.setName(oi.getMenuItem().getName());
			r.setImageUrl(oi.getMenuItem().getImageUrl());
			r.setQuantity(oi.getQuantity());
			r.setPrice(oi.getPrice());
			r.setSubtotal(oi.getPrice().multiply(BigDecimal.valueOf(oi.getQuantity())));
			return r;
		}).toList();

		res.setItems(items);
		return res;
	}
}
