package com.medicare.controller;

import com.medicare.dto.response.ApiResponse;
import com.medicare.dto.response.DashboardResponse;
import com.medicare.dto.response.MedicalStoreResponse;
import com.medicare.dto.response.UserResponse;
import com.medicare.service.impl.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin", description = "Admin-only APIs")
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/dashboard")
    @Operation(summary = "Get admin dashboard analytics")
    public ResponseEntity<ApiResponse<DashboardResponse>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getDashboard()));
    }

    @GetMapping("/users")
    @Operation(summary = "Get all users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllUsers()));
    }

    @PatchMapping("/users/{userId}/toggle")
    @Operation(summary = "Block/Unblock a user")
    public ResponseEntity<ApiResponse<UserResponse>> toggleUser(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success("User status updated", adminService.toggleUserStatus(userId)));
    }

    @GetMapping("/stores")
    @Operation(summary = "Get all medical stores")
    public ResponseEntity<ApiResponse<List<MedicalStoreResponse>>> getAllStores() {
        return ResponseEntity.ok(ApiResponse.success(adminService.getAllStores()));
    }
}
