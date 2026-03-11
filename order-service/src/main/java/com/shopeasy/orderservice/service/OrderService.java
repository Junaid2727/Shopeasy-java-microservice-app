package com.shopeasy.orderservice.service;

import com.shopeasy.orderservice.client.ProductClient;
import com.shopeasy.orderservice.model.Order;
import com.shopeasy.orderservice.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductClient productClient;  // ← Injecting our Product Service client

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    public Order createOrder(Long userId, Long productId, Integer quantity) {
        // Step 1: Call Product Service to get product details
        Map product = productClient.getProductById(productId);
        if (product == null) {
            throw new RuntimeException("Product not found with id: " + productId);
        }

        // Step 2: Check if enough stock is available
        Integer stock = (Integer) product.get("stock");
        if (stock < quantity) {
            throw new RuntimeException("Insufficient stock. Available: " + stock);
        }

        // Step 3: Calculate total price
        Double price = (Double) product.get("price");
        Double totalPrice = price * quantity;

        // Step 4: Create and save the order
        Order order = new Order(userId, productId, quantity, totalPrice);
        order.setStatus("CONFIRMED");
        return orderRepository.save(order);
    }

    public Order updateOrderStatus(Long id, String status) {
        return orderRepository.findById(id).map(order -> {
            order.setStatus(status);
            return orderRepository.save(order);
        }).orElseThrow(() -> new RuntimeException("Order not found with id: " + id));
    }
}
