package com.lunchbox_backend.app.service;

import com.lunchbox_backend.app.model.Order;
import java.util.List;

public interface OrderServices {
    Order placeOrder(Order order);
    Order getOrderById(String id);
    List<Order> getAllOrders();
    List<Order> getOrdersByUserId(String userId);
    Order updateOrderStatus(String id, String orderStatus);
    Order requestReturnOrder(String id, String returnReason);
    void deleteOrder(String id);
}