package com.medicare.controller;

import com.medicare.dto.request.OrderRequest;
import com.medicare.dto.response.ApiResponse;
import com.medicare.dto.response.OrderResponse;
import com.medicare.entity.OrderStatus;
import com.medicare.entity.User;
import com.medicare.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Order management APIs")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    @Operation(summary = "Place a new order")
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(@Valid @RequestBody OrderRequest request,
                                                                  Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success("Order placed successfully",
                orderService.placeOrder(user.getId(), request)));
    }

    @GetMapping("/my-orders")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    @Operation(summary = "Get logged-in user's orders")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getMyOrders(Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(orderService.getUserOrders(user.getId())));
    }

    @GetMapping("/store/{storeId}")
    @PreAuthorize("hasAnyRole('MEDICAL_TEAM', 'ADMIN')")
    @Operation(summary = "Get orders for a medical store")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getStoreOrders(@PathVariable Long storeId) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getStoreOrders(storeId)));
    }

    @PatchMapping("/{orderId}/status")
    @PreAuthorize("hasAnyRole('MEDICAL_TEAM', 'ADMIN')")
    @Operation(summary = "Update order status")
    public ResponseEntity<ApiResponse<OrderResponse>> updateStatus(@PathVariable Long orderId,
                                                                    @RequestParam OrderStatus status) {
        return ResponseEntity.ok(ApiResponse.success("Status updated", orderService.updateOrderStatus(orderId, status)));
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Get order by ID")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(ApiResponse.success(orderService.getOrderById(orderId)));
    }
}
