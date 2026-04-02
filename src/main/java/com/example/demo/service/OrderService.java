package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.example.demo.client.CartClient;
import com.example.demo.client.WalletClient;
import com.example.demo.dto.CartItemDTO;
import com.example.demo.entity.Order;
import com.example.demo.entity.OrderItem;
import com.example.demo.repository.OrderRepository;

@Service
public class OrderService {

    private CartClient cartClient;
    private WalletClient walletClient;
    private OrderRepository orderRepository;

    // ✅ Constructor Injection
    public OrderService(CartClient cartClient,
                        WalletClient walletClient,
                        OrderRepository orderRepository) {
        this.cartClient = cartClient;
        this.walletClient = walletClient;
        this.orderRepository = orderRepository;
    }

    // 🔥 PLACE ORDER (Checkout)
    public String placeOrder(Long id) {

        // 🔥 Get user from JWT
        String username = SecurityContextHolder
                            .getContext()
                            .getAuthentication()
                            .getName();

        Long userId = Long.parseLong(username); // or map username → id

        // 1. Get cart items
        List<CartItemDTO> cartItems = cartClient.getCartItems(userId);

        if (cartItems == null || cartItems.isEmpty()) {
            return "Cart is empty!";
        }

        // 2. Calculate total
        double total = cartItems.stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();

        // 3. Create order FIRST (PENDING)
        Order order = new Order();
        order.setUserId(userId);
        order.setTotalAmount(total);
        order.setStatus("PENDING"); // 🔥 important
        order.setOrderDate(LocalDateTime.now());

        // 4. Create OrderItems
        List<OrderItem> orderItems = cartItems.stream().map(item -> {
            OrderItem oi = new OrderItem();
            oi.setProductId(item.getProductId());
            oi.setQuantity(item.getQuantity());
            oi.setPrice(item.getPrice());
            oi.setOrder(order);
            return oi;
        }).toList();

        order.setItems(orderItems);

        // Save initial order
        orderRepository.save(order);

        // 5. Payment
        boolean isPaid;
        try {
            isPaid = walletClient.deductAmount(userId, total);
        } catch (Exception e) {
            System.out.println("Wallet service failed");
            isPaid = false;
        }

        // 6. Update status
        if (isPaid) {
            order.setStatus("SUCCESS");
        } else {
            order.setStatus("FAILED");
        }

        orderRepository.save(order); // update

        if (!isPaid) {
            return "Payment failed!";
        }

        // 7. Clear cart
        try {
            cartClient.clearCart(userId);
        } catch (Exception e) {
            System.out.println("Cart clear failed");
        }

        return "Order placed successfully!";
    }

    // 🔥 VIEW ORDERS (IMPORTANT FEATURE)
    public List<Order> getUserOrders(Long userId) {
        return orderRepository.findByUserId(userId);
    }
    
 // 🔥 Get order by ID
    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId).orElse(null);
    }

    // 🔥 Update status
    public String updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId).orElse(null);

        if (order == null) {
            return "Order not found";
        }

        order.setStatus(status);
        orderRepository.save(order);

        return "Status updated";
    }
}