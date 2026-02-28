package com.medicare.controller;

import com.medicare.dto.request.MedicalStoreRequest;
import com.medicare.dto.response.ApiResponse;
import com.medicare.dto.response.MedicalStoreResponse;
import com.medicare.entity.User;
import com.medicare.service.impl.MedicalStoreService;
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
@RequestMapping("/api/stores")
@RequiredArgsConstructor
@Tag(name = "Medical Stores", description = "Medical store management APIs")
public class MedicalStoreController {

    private final MedicalStoreService storeService;

    @GetMapping
    @Operation(summary = "Get all active medical stores")
    public ResponseEntity<ApiResponse<List<MedicalStoreResponse>>> getAllStores() {
        return ResponseEntity.ok(ApiResponse.success(storeService.getAllStores()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get store by ID")
    public ResponseEntity<ApiResponse<MedicalStoreResponse>> getStore(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(storeService.getStoreById(id)));
    }

    @GetMapping("/my-stores")
    @PreAuthorize("hasAnyRole('MEDICAL_TEAM', 'ADMIN')")
    @Operation(summary = "Get stores owned by current user")
    public ResponseEntity<ApiResponse<List<MedicalStoreResponse>>> getMyStores(Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(storeService.getMyStores(user.getId())));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('MEDICAL_TEAM', 'ADMIN')")
    @Operation(summary = "Create a medical store")
    public ResponseEntity<ApiResponse<MedicalStoreResponse>> createStore(@Valid @RequestBody MedicalStoreRequest request,
                                                                          Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success("Store created", storeService.createStore(user.getId(), request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MEDICAL_TEAM', 'ADMIN')")
    @Operation(summary = "Update a medical store")
    public ResponseEntity<ApiResponse<MedicalStoreResponse>> updateStore(@PathVariable Long id,
                                                                          @Valid @RequestBody MedicalStoreRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Store updated", storeService.updateStore(id, request)));
    }
}
