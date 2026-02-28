package com.medicare.service;

import com.medicare.dto.request.OrderRequest;
import com.medicare.dto.response.OrderResponse;
import com.medicare.entity.OrderStatus;

import java.math.BigDecimal;
import java.util.List;

public interface OrderService {
    OrderResponse placeOrder(Long userId, OrderRequest request);
    List<OrderResponse> getUserOrders(Long userId);
    List<OrderResponse> getStoreOrders(Long storeId);
    OrderResponse updateOrderStatus(Long orderId, OrderStatus status);
    OrderResponse getOrderById(Long orderId);
    BigDecimal getStoreTotalSales(Long storeId);
    List<Object[]> getMonthlyRevenue(Long storeId);
}
