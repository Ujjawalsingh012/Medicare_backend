package com.medicare.repository;

import com.medicare.entity.Order;
import com.medicare.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Order> findByMedicalStoreIdOrderByCreatedAtDesc(Long storeId);
    List<Order> findByMedicalStoreIdAndStatusOrderByCreatedAtDesc(Long storeId, OrderStatus status);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.medicalStore.id = :storeId AND o.status = 'DELIVERED'")
    BigDecimal getTotalSalesByStore(@Param("storeId") Long storeId);

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.medicalStore.id = :storeId " +
           "AND o.status = 'DELIVERED' AND o.createdAt BETWEEN :start AND :end")
    BigDecimal getMonthlyRevenue(@Param("storeId") Long storeId,
                                  @Param("start") LocalDateTime start,
                                  @Param("end") LocalDateTime end);

    @Query("SELECT o.medicalStore.id, o.medicalStore.name, COALESCE(SUM(o.totalAmount), 0) as total " +
           "FROM Order o WHERE o.status = 'DELIVERED' " +
           "GROUP BY o.medicalStore.id, o.medicalStore.name ORDER BY total DESC")
    List<Object[]> getTopSellingStores();

    @Query("SELECT MONTH(o.createdAt), SUM(o.totalAmount) FROM Order o " +
           "WHERE o.status = 'DELIVERED' AND YEAR(o.createdAt) = :year " +
           "GROUP BY MONTH(o.createdAt) ORDER BY MONTH(o.createdAt)")
    List<Object[]> getMonthlyRevenueAll(@Param("year") int year);

    long count();
}
