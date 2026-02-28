package com.medicare.service.impl;

import com.medicare.dto.request.OrderRequest;
import com.medicare.dto.response.OrderResponse;
import com.medicare.entity.*;
import com.medicare.exception.BadRequestException;
import com.medicare.exception.ResourceNotFoundException;
import com.medicare.repository.*;
import com.medicare.service.OrderService;

import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
	
	@Builder  // ← must add this
    public static class OrderItemResponse {
        private String name;
    }

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final MedicineRepository medicineRepository;
    private final MedicalStoreRepository medicalStoreRepository;
    private final UserRepository userRepository;
    private final CartItemRepository cartItemRepository;

    @Override
    @Transactional
    public OrderResponse placeOrder(Long userId, OrderRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        MedicalStore store = medicalStoreRepository.findById(request.getMedicalStoreId())
                .orElseThrow(() -> new ResourceNotFoundException("Medical Store", request.getMedicalStoreId()));

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        Order order = Order.builder()
                .user(user)
                .medicalStore(store)
                .totalAmount(BigDecimal.ZERO)
                .address(request.getAddress())
                .build();

        order = orderRepository.save(order);

        for (OrderRequest.OrderItemRequest itemReq : request.getItems()) {
            Medicine medicine = medicineRepository.findById(itemReq.getMedicineId())
                    .orElseThrow(() -> new ResourceNotFoundException("Medicine", itemReq.getMedicineId()));

            if (medicine.getStock() < itemReq.getQuantity()) {
                throw new BadRequestException("Insufficient stock for medicine: " + medicine.getName());
            }

            medicine.setStock(medicine.getStock() - itemReq.getQuantity());
            medicineRepository.save(medicine);

            BigDecimal itemTotal = medicine.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            totalAmount = totalAmount.add(itemTotal);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .medicine(medicine)
                    .quantity(itemReq.getQuantity())
                    .price(medicine.getPrice())
                    .build();
            orderItems.add(orderItemRepository.save(orderItem));
        }

        order.setTotalAmount(totalAmount);
        order.setOrderItems(orderItems);
        orderRepository.save(order);

        // Clear cart items
        cartItemRepository.deleteByUserId(userId);

        return mapToResponse(order);
    }

    @Override
    public List<OrderResponse> getUserOrders(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<OrderResponse> getStoreOrders(Long storeId) {
        return orderRepository.findByMedicalStoreIdOrderByCreatedAtDesc(storeId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        order.setStatus(status);
        return mapToResponse(orderRepository.save(order));
    }

    @Override
    public OrderResponse getOrderById(Long orderId) {
        return mapToResponse(orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId)));
    }

    @Override
    public BigDecimal getStoreTotalSales(Long storeId) {
        return orderRepository.getTotalSalesByStore(storeId);
    }

    @Override
    public List<Object[]> getMonthlyRevenue(Long storeId) {
        LocalDateTime start = LocalDateTime.now().withDayOfYear(1).withHour(0);
        LocalDateTime end = LocalDateTime.now();
        // returns from the repo directly grouped by month
        return orderRepository.getTopSellingStores();
    }

    private OrderResponse mapToResponse(Order order) {
        List<OrderResponse.OrderItemResponse> items = new ArrayList<>();
        if (order.getOrderItems() != null) {
            items = order.getOrderItems().stream().map(item ->
                    OrderResponse.OrderItemResponse.builder()
                            .id(item.getId())
                            .medicineId(item.getMedicine().getId())
                            .medicineName(item.getMedicine().getName())
                            .quantity(item.getQuantity())
                            .price(item.getPrice())
                            .subtotal(item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                            .build()
            ).collect(Collectors.toList());
        }

        return OrderResponse.builder()
                .id(order.getId())
                .userId(order.getUser().getId())
                .userName(order.getUser().getName())
                .medicalStoreId(order.getMedicalStore().getId())
                .medicalStoreName(order.getMedicalStore().getName())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .address(order.getAddress())
                .createdAt(order.getCreatedAt())
                .items(items)
                .build();
    }
}
