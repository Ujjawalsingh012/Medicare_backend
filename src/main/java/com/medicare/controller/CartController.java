package com.medicare.controller;

import com.medicare.dto.request.CartRequest;
import com.medicare.dto.response.ApiResponse;
import com.medicare.dto.response.CartItemResponse;
import com.medicare.entity.User;
import com.medicare.service.CartService;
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
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@Tag(name = "Cart", description = "Shopping cart APIs")
@PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
public class CartController {

    private final CartService cartService;

    @PostMapping
    @Operation(summary = "Add item to cart")
    public ResponseEntity<ApiResponse<CartItemResponse>> addToCart(@Valid @RequestBody CartRequest request,
                                                                    Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success("Added to cart", cartService.addToCart(user.getId(), request)));
    }

    @GetMapping
    @Operation(summary = "Get cart items")
    public ResponseEntity<ApiResponse<List<CartItemResponse>>> getCart(Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(cartService.getCart(user.getId())));
    }

    @PutMapping("/{cartItemId}")
    @Operation(summary = "Update cart item quantity")
    public ResponseEntity<ApiResponse<CartItemResponse>> updateCart(@PathVariable Long cartItemId,
                                                                     @RequestParam Integer quantity,
                                                                     Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success("Cart updated",
                cartService.updateCartItem(user.getId(), cartItemId, quantity)));
    }

    @DeleteMapping("/{medicineId}")
    @Operation(summary = "Remove item from cart")
    public ResponseEntity<ApiResponse<Void>> removeFromCart(@PathVariable Long medicineId, Authentication auth) {
        User user = (User) auth.getPrincipal();
        cartService.removeFromCart(user.getId(), medicineId);
        return ResponseEntity.ok(ApiResponse.success("Item removed", null));
    }

    @DeleteMapping
    @Operation(summary = "Clear cart")
    public ResponseEntity<ApiResponse<Void>> clearCart(Authentication auth) {
        User user = (User) auth.getPrincipal();
        cartService.clearCart(user.getId());
        return ResponseEntity.ok(ApiResponse.success("Cart cleared", null));
    }
}
