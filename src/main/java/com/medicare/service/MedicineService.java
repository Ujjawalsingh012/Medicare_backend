package com.medicare.service;

import com.medicare.dto.request.MedicineRequest;
import com.medicare.dto.response.MedicineResponse;

import java.util.List;

public interface MedicineService {
    MedicineResponse addMedicine(MedicineRequest request);
    MedicineResponse updateMedicine(Long id, MedicineRequest request);
    MedicineResponse updateStock(Long id, Integer stock);
    MedicineResponse updatePrice(Long id, java.math.BigDecimal price);
    void deleteMedicine(Long id);
    MedicineResponse getMedicineById(Long id);
    List<MedicineResponse> getAllMedicines(String sortBy, String name, Long storeId);
    List<MedicineResponse> compareMedicinesByName(String name);
    List<MedicineResponse> getMedicinesByStore(Long storeId);
    List<MedicineResponse> getAlternativeMedicines(Long medicineId);
}
