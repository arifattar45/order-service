package com.example.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.entity.Order;
import com.example.demo.service.OrderService;

@RestController
@RequestMapping("/orders")
public class OrderController {

	@Autowired
    private OrderService orderService;

    // ✅ Constructor Injection
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // 🔥 PLACE ORDER
    @PostMapping("/place")
    public String placeOrder(@RequestParam Long userId) {
        return orderService.placeOrder(userId);
    }

    // 🔥 VIEW USER ORDERS
    @GetMapping("/user/{userId}")
    public List<Order> getOrders(@PathVariable Long userId) {
        return orderService.getUserOrders(userId);
    }

    // 🔥 OPTIONAL: GET ORDER BY ID
    @GetMapping("/{orderId}")
    public Order getOrderById(@PathVariable Long orderId) {
        return orderService.getOrderById(orderId);
    }

    // 🔥 OPTIONAL: UPDATE STATUS (for testing)
    @PutMapping("/{orderId}/status")
    public String updateStatus(@PathVariable Long orderId,
                              @RequestParam String status) {
        return orderService.updateOrderStatus(orderId, status);
    }
}