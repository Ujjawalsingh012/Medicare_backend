package com.medicare.repository;

import com.medicare.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUserId(Long userId);
    Optional<CartItem> findByUserIdAndMedicineId(Long userId, Long medicineId);
    void deleteByUserId(Long userId);
    void deleteByUserIdAndMedicineId(Long userId, Long medicineId);
}
