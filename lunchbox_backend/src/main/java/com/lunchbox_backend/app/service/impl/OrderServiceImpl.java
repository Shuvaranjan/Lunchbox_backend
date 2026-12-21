package com.lunchbox_backend.app.service.impl;

import com.lunchbox_backend.app.exception.ResourceNotFoundException;
import com.lunchbox_backend.app.model.Order;
import com.lunchbox_backend.app.repository.OrderRepository;
import com.lunchbox_backend.app.service.OrderServices;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderServices {

    private final OrderRepository orderRepository;

    @Override
    public Order placeOrder(Order order) {
        return orderRepository.save(order);
    }

    @Override
    public Order getOrderById(String id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }

    @Override
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Override
    public List<Order> getOrdersByUserId(String userId) {
        return orderRepository.findByUserId(userId);
    }

    @Override
    public Order updateOrderStatus(String id, String orderStatus) {
        System.out.println("DEBUG [UPDATE] -> Order ID: " + id + " | New Status: " + orderStatus);
        Order existingOrder = getOrderById(id);
        existingOrder.setOrderStatus(orderStatus);

        if ("CONFIRMED".equalsIgnoreCase(orderStatus)) {
            existingOrder.setPaymentStatus("PAID");
        } else if ("RETURNED".equalsIgnoreCase(orderStatus)) {
            existingOrder.setPaymentStatus("REFUNDED");
        }
        return orderRepository.save(existingOrder);
    }

    @Override
    public Order requestReturnOrder(String id, String returnReason) {
        Order existingOrder = getOrderById(id);
        System.out.println("DEBUG [RETURN] -> Order ID: " + id + " | DB Status: " + existingOrder.getOrderStatus());

        if (!"DELIVERED".equalsIgnoreCase(existingOrder.getOrderStatus())) {
            throw new IllegalStateException("Only delivered orders can be returned.");
        }

        if (Boolean.TRUE.equals(existingOrder.getReturnRequested())) {
            throw new IllegalStateException("Return already requested for this order.");
        }

        existingOrder.setReturnRequested(true);
        existingOrder.setReturnReason(returnReason);
        existingOrder.setReturnDate(LocalDateTime.now());
        existingOrder.setOrderStatus("RETURN_REQUESTED");

        return orderRepository.save(existingOrder);
    }

    @Override
    public void deleteOrder(String id) {
        Order existingOrder = getOrderById(id);
        orderRepository.delete(existingOrder);
    }
}