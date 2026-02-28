package com.medicare.repository;

import com.medicare.entity.MedicalStore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicalStoreRepository extends JpaRepository<MedicalStore, Long> {
    List<MedicalStore> findByActiveTrue();
    List<MedicalStore> findByOwnerId(Long ownerId);
}
