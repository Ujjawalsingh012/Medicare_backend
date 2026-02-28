package com.medicare.repository;

import com.medicare.entity.Medicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicineRepository extends JpaRepository<Medicine, Long> {

    List<Medicine> findByActiveTrueOrderByPriceAsc();
    List<Medicine> findByActiveTrueOrderByPriceDesc();
    List<Medicine> findByActiveTrueOrderByNameAsc();

    List<Medicine> findByMedicalStoreIdAndActiveTrue(Long storeId);

    @Query("SELECT m FROM Medicine m WHERE m.active = true AND LOWER(m.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Medicine> findByNameContainingIgnoreCaseAndActiveTrue(@Param("name") String name);

    @Query("SELECT m FROM Medicine m WHERE m.active = true AND LOWER(m.name) LIKE LOWER(CONCAT('%', :name, '%')) ORDER BY m.price ASC")
    List<Medicine> findSameNameMedicinesSortedByPrice(@Param("name") String name);

    long countByActiveTrue();

    @Query("SELECT m FROM Medicine m WHERE m.active = true AND m.stock > 0 ORDER BY m.price ASC")
    List<Medicine> findAvailableMedicines();
}
