package com.data.repository;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.data.model.Order;
import com.data.model.OrderStatus;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

   
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    
    List<Order> findAllByOrderByCreatedAtDesc();

    List<Order> findByStatusOrderByCreatedAtDesc(OrderStatus status);

    java.util.Optional<Order> findByRazorpayOrderId(String razorpayOrderId);
}

