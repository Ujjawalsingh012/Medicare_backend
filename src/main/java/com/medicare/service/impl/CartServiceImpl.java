package com.medicare.service.impl;

import com.medicare.dto.request.CartRequest;
import com.medicare.dto.response.CartItemResponse;
import com.medicare.entity.CartItem;
import com.medicare.entity.Medicine;
import com.medicare.entity.User;
import com.medicare.exception.BadRequestException;
import com.medicare.exception.ResourceNotFoundException;
import com.medicare.repository.CartItemRepository;
import com.medicare.repository.MedicineRepository;
import com.medicare.repository.UserRepository;
import com.medicare.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartItemRepository cartItemRepository;
    private final MedicineRepository medicineRepository;
    private final UserRepository userRepository;

    @Override
    public CartItemResponse addToCart(Long userId, CartRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        Medicine medicine = medicineRepository.findById(request.getMedicineId())
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", request.getMedicineId()));

        if (medicine.getStock() < request.getQuantity()) {
            throw new BadRequestException("Insufficient stock");
        }

        CartItem cartItem = cartItemRepository
                .findByUserIdAndMedicineId(userId, request.getMedicineId())
                .map(existing -> {
                    existing.setQuantity(existing.getQuantity() + request.getQuantity());
                    return existing;
                })
                .orElse(CartItem.builder()
                        .user(user)
                        .medicine(medicine)
                        .quantity(request.getQuantity())
                        .build());

        return mapToResponse(cartItemRepository.save(cartItem));
    }

    @Override
    public List<CartItemResponse> getCart(Long userId) {
        return cartItemRepository.findByUserId(userId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public CartItemResponse updateCartItem(Long userId, Long cartItemId, Integer quantity) {
        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart item", cartItemId));

        if (!cartItem.getUser().getId().equals(userId)) {
            throw new BadRequestException("Unauthorized");
        }

        if (quantity <= 0) {
            cartItemRepository.delete(cartItem);
            return null;
        }

        cartItem.setQuantity(quantity);
        return mapToResponse(cartItemRepository.save(cartItem));
    }

    @Override
    @Transactional
    public void removeFromCart(Long userId, Long medicineId) {
        cartItemRepository.deleteByUserIdAndMedicineId(userId, medicineId);
    }

    @Override
    @Transactional
    public void clearCart(Long userId) {
        cartItemRepository.deleteByUserId(userId);
    }

    private CartItemResponse mapToResponse(CartItem item) {
        BigDecimal subtotal = item.getMedicine().getPrice()
                .multiply(BigDecimal.valueOf(item.getQuantity()));
        return CartItemResponse.builder()
                .id(item.getId())
                .medicineId(item.getMedicine().getId())
                .medicineName(item.getMedicine().getName())
                .price(item.getMedicine().getPrice())
                .quantity(item.getQuantity())
                .subtotal(subtotal)
                .availableStock(item.getMedicine().getStock())
                .medicalStoreId(item.getMedicine().getMedicalStore().getId())
                .medicalStoreName(item.getMedicine().getMedicalStore().getName())
                .build();
    }
}
