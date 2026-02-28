package com.medicare.controller;

import com.medicare.dto.request.MedicineRequest;
import com.medicare.dto.response.ApiResponse;
import com.medicare.dto.response.MedicineResponse;
import com.medicare.service.MedicineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/medicines")
@RequiredArgsConstructor
@Tag(name = "Medicines", description = "Medicine management APIs")
public class MedicineController {

    private final MedicineService medicineService;

    @GetMapping
    @Operation(summary = "Get all medicines with optional filters")
    public ResponseEntity<ApiResponse<List<MedicineResponse>>> getAllMedicines(
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long storeId) {
        return ResponseEntity.ok(ApiResponse.success(medicineService.getAllMedicines(sortBy, name, storeId)));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get medicine by ID")
    public ResponseEntity<ApiResponse<MedicineResponse>> getMedicineById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(medicineService.getMedicineById(id)));
    }

    @GetMapping("/compare")
    @Operation(summary = "Compare same medicine from multiple stores")
    public ResponseEntity<ApiResponse<List<MedicineResponse>>> compareMedicines(@RequestParam String name) {
        return ResponseEntity.ok(ApiResponse.success(medicineService.compareMedicinesByName(name)));
    }

    @GetMapping("/{id}/alternatives")
    @Operation(summary = "Get alternative medicines (AI suggestion)")
    public ResponseEntity<ApiResponse<List<MedicineResponse>>> getAlternatives(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(medicineService.getAlternativeMedicines(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('MEDICAL_TEAM', 'ADMIN')")
    @Operation(summary = "Add new medicine")
    public ResponseEntity<ApiResponse<MedicineResponse>> addMedicine(@Valid @RequestBody MedicineRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Medicine added successfully", medicineService.addMedicine(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MEDICAL_TEAM', 'ADMIN')")
    @Operation(summary = "Update medicine")
    public ResponseEntity<ApiResponse<MedicineResponse>> updateMedicine(@PathVariable Long id,
                                                                         @Valid @RequestBody MedicineRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Medicine updated", medicineService.updateMedicine(id, request)));
    }

    @PatchMapping("/{id}/stock")
    @PreAuthorize("hasAnyRole('MEDICAL_TEAM', 'ADMIN')")
    @Operation(summary = "Update medicine stock")
    public ResponseEntity<ApiResponse<MedicineResponse>> updateStock(@PathVariable Long id,
                                                                       @RequestParam Integer stock) {
        return ResponseEntity.ok(ApiResponse.success("Stock updated", medicineService.updateStock(id, stock)));
    }

    @PatchMapping("/{id}/price")
    @PreAuthorize("hasAnyRole('MEDICAL_TEAM', 'ADMIN')")
    @Operation(summary = "Update medicine price")
    public ResponseEntity<ApiResponse<MedicineResponse>> updatePrice(@PathVariable Long id,
                                                                       @RequestParam BigDecimal price) {
        return ResponseEntity.ok(ApiResponse.success("Price updated", medicineService.updatePrice(id, price)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('MEDICAL_TEAM', 'ADMIN')")
    @Operation(summary = "Delete medicine")
    public ResponseEntity<ApiResponse<Void>> deleteMedicine(@PathVariable Long id) {
        medicineService.deleteMedicine(id);
        return ResponseEntity.ok(ApiResponse.success("Medicine deleted", null));
    }
}
