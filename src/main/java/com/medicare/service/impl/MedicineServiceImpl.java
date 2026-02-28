package com.medicare.service.impl;

import com.medicare.dto.request.MedicineRequest;
import com.medicare.dto.response.MedicineResponse;
import com.medicare.entity.Medicine;
import com.medicare.entity.MedicalStore;
import com.medicare.exception.BadRequestException;
import com.medicare.exception.ResourceNotFoundException;
import com.medicare.repository.MedicalStoreRepository;
import com.medicare.repository.MedicineRepository;
import com.medicare.service.MedicineService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicineServiceImpl implements MedicineService {

    private final MedicineRepository medicineRepository;
    private final MedicalStoreRepository medicalStoreRepository;

    @Override
    public MedicineResponse addMedicine(MedicineRequest request) {
        MedicalStore store = medicalStoreRepository.findById(request.getMedicalStoreId())
                .orElseThrow(() -> new ResourceNotFoundException("Medical Store", request.getMedicalStoreId()));

        Medicine medicine = Medicine.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .stock(request.getStock())
                .category(request.getCategory())
                .manufacturer(request.getManufacturer())
                .medicalStore(store)
                .build();

        return mapToResponse(medicineRepository.save(medicine));
    }

    @Override
    public MedicineResponse updateMedicine(Long id, MedicineRequest request) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", id));

        MedicalStore store = medicalStoreRepository.findById(request.getMedicalStoreId())
                .orElseThrow(() -> new ResourceNotFoundException("Medical Store", request.getMedicalStoreId()));

        medicine.setName(request.getName());
        medicine.setDescription(request.getDescription());
        medicine.setPrice(request.getPrice());
        medicine.setStock(request.getStock());
        medicine.setCategory(request.getCategory());
        medicine.setManufacturer(request.getManufacturer());
        medicine.setMedicalStore(store);

        return mapToResponse(medicineRepository.save(medicine));
    }

    @Override
    public MedicineResponse updateStock(Long id, Integer stock) {
        if (stock < 0) throw new BadRequestException("Stock cannot be negative");
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", id));
        medicine.setStock(stock);
        return mapToResponse(medicineRepository.save(medicine));
    }

    @Override
    public MedicineResponse updatePrice(Long id, BigDecimal price) {
        if (price.compareTo(BigDecimal.ZERO) <= 0) throw new BadRequestException("Price must be greater than 0");
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", id));
        medicine.setPrice(price);
        return mapToResponse(medicineRepository.save(medicine));
    }

    @Override
    public void deleteMedicine(Long id) {
        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", id));
        medicine.setActive(false);
        medicineRepository.save(medicine);
    }

    @Override
    public MedicineResponse getMedicineById(Long id) {
        return mapToResponse(medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", id)));
    }

    @Override
    public List<MedicineResponse> getAllMedicines(String sortBy, String name, Long storeId) {
        List<Medicine> medicines;

        if (name != null && !name.isBlank()) {
            medicines = medicineRepository.findByNameContainingIgnoreCaseAndActiveTrue(name);
        } else if (storeId != null) {
            medicines = medicineRepository.findByMedicalStoreIdAndActiveTrue(storeId);
        } else if ("price_asc".equalsIgnoreCase(sortBy)) {
            medicines = medicineRepository.findByActiveTrueOrderByPriceAsc();
        } else if ("price_desc".equalsIgnoreCase(sortBy)) {
            medicines = medicineRepository.findByActiveTrueOrderByPriceDesc();
        } else {
            medicines = medicineRepository.findByActiveTrueOrderByNameAsc();
        }

        return medicines.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<MedicineResponse> compareMedicinesByName(String name) {
        return medicineRepository.findSameNameMedicinesSortedByPrice(name)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<MedicineResponse> getMedicinesByStore(Long storeId) {
        return medicineRepository.findByMedicalStoreIdAndActiveTrue(storeId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<MedicineResponse> getAlternativeMedicines(Long medicineId) {
        Medicine medicine = medicineRepository.findById(medicineId)
                .orElseThrow(() -> new ResourceNotFoundException("Medicine", medicineId));

        // Get medicines with similar names from different stores, sorted by price
        return medicineRepository.findSameNameMedicinesSortedByPrice(medicine.getName())
                .stream()
                .filter(m -> !m.getId().equals(medicineId))
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public MedicineResponse mapToResponse(Medicine medicine) {
        return MedicineResponse.builder()
                .id(medicine.getId())
                .name(medicine.getName())
                .description(medicine.getDescription())
                .price(medicine.getPrice())
                .stock(medicine.getStock())
                .category(medicine.getCategory())
                .manufacturer(medicine.getManufacturer())
                .medicalStoreId(medicine.getMedicalStore().getId())
                .medicalStoreName(medicine.getMedicalStore().getName())
                .storeLocation(medicine.getMedicalStore().getLocation())
                .active(medicine.isActive())
                .createdAt(medicine.getCreatedAt())
                .build();
    }
}
