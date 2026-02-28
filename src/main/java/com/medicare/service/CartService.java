package com.medicare.service;

import com.medicare.dto.request.CartRequest;
import com.medicare.dto.response.CartItemResponse;

import java.util.List;

public interface CartService {
    CartItemResponse addToCart(Long userId, CartRequest request);
    List<CartItemResponse> getCart(Long userId);
    CartItemResponse updateCartItem(Long userId, Long cartItemId, Integer quantity);
    void removeFromCart(Long userId, Long medicineId);
    void clearCart(Long userId);
}
