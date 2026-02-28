package com.medicare.service.impl;

import com.medicare.dto.response.DashboardResponse;
import com.medicare.dto.response.MedicalStoreResponse;
import com.medicare.dto.response.UserResponse;
import com.medicare.entity.MedicalStore;
import com.medicare.entity.Role;
import com.medicare.entity.User;
import com.medicare.exception.ResourceNotFoundException;
import com.medicare.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Month;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final MedicalStoreRepository medicalStoreRepository;
    private final MedicineRepository medicineRepository;
    private final OrderRepository orderRepository;

    public DashboardResponse getDashboard() {
        long totalUsers = userRepository.countByRole(Role.CUSTOMER);
        long totalMedicalTeams = userRepository.countByRole(Role.MEDICAL_TEAM);
        long totalMedicines = medicineRepository.countByActiveTrue();
        long totalOrders = orderRepository.count();

        List<Object[]> topStoresRaw = orderRepository.getTopSellingStores();
        List<DashboardResponse.StoreRevenue> topStores = topStoresRaw.stream()
                .limit(5)
                .map(row -> DashboardResponse.StoreRevenue.builder()
                        .storeId((Long) row[0])
                        .storeName((String) row[1])
                        .revenue((BigDecimal) row[2])
                        .build())
                .collect(Collectors.toList());

        BigDecimal totalRevenue = topStoresRaw.stream()
                .map(row -> (BigDecimal) row[2])
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int currentYear = LocalDateTime.now().getYear();
        List<Object[]> monthlyRaw = orderRepository.getMonthlyRevenueAll(currentYear);
        Map<String, BigDecimal> monthlyRevenue = new LinkedHashMap<>();
        for (int i = 1; i <= 12; i++) {
            monthlyRevenue.put(Month.of(i).name(), BigDecimal.ZERO);
        }
        for (Object[] row : monthlyRaw) {
            int month = ((Number) row[0]).intValue();
            BigDecimal amount = (BigDecimal) row[1];
            monthlyRevenue.put(Month.of(month).name(), amount);
        }

        return DashboardResponse.builder()
                .totalUsers(totalUsers)
                .totalMedicalTeams(totalMedicalTeams)
                .totalMedicines(totalMedicines)
                .totalOrders(totalOrders)
                .totalRevenue(totalRevenue)
                .topStores(topStores)
                .monthlyRevenue(monthlyRevenue)
                .build();
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(this::mapToUserResponse).collect(Collectors.toList());
    }

    public UserResponse toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        user.setActive(!user.isActive());
        return mapToUserResponse(userRepository.save(user));
    }

    public List<MedicalStoreResponse> getAllStores() {
        return medicalStoreRepository.findAll().stream().map(this::mapToStoreResponse).collect(Collectors.toList());
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .lastLogin(user.getLastLogin())
                .build();
    }

    private MedicalStoreResponse mapToStoreResponse(MedicalStore store) {
        return MedicalStoreResponse.builder()
                .id(store.getId())
                .name(store.getName())
                .location(store.getLocation())
                .ownerId(store.getOwner() != null ? store.getOwner().getId() : null)
                .ownerName(store.getOwner() != null ? store.getOwner().getName() : null)
                .active(store.isActive())
                .build();
    }
}
