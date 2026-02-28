package com.medicare.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {
    private long totalUsers;
    private long totalMedicalTeams;
    private long totalMedicines;
    private long totalOrders;
    private BigDecimal totalRevenue;
    private List<StoreRevenue> topStores;
    private Map<String, BigDecimal> monthlyRevenue;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StoreRevenue {
        private Long storeId;
        private String storeName;
        private BigDecimal revenue;
    }
}
