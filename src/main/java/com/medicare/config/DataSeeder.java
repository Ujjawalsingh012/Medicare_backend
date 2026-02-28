package com.medicare.config;

import com.medicare.entity.*;
import com.medicare.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final MedicalStoreRepository storeRepository;
    private final MedicineRepository medicineRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Data already seeded, skipping...");
            return;
        }

        log.info("Seeding initial data...");

        // Create Admin
        User admin = userRepository.save(User.builder()
                .name("Admin User")
                .email("admin@medicare.com")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .build());

        // Create Medical Team Users
        User medTeam1 = userRepository.save(User.builder()
                .name("Dr. Sharma Pharmacy")
                .email("sharma@medicare.com")
                .password(passwordEncoder.encode("med123"))
                .role(Role.MEDICAL_TEAM)
                .build());

        User medTeam2 = userRepository.save(User.builder()
                .name("City Medical Store")
                .email("citymed@medicare.com")
                .password(passwordEncoder.encode("med123"))
                .role(Role.MEDICAL_TEAM)
                .build());

        // Create Customer Users
        userRepository.save(User.builder()
                .name("John Doe")
                .email("john@example.com")
                .password(passwordEncoder.encode("customer123"))
                .role(Role.CUSTOMER)
                .build());

        userRepository.save(User.builder()
                .name("Jane Smith")
                .email("jane@example.com")
                .password(passwordEncoder.encode("customer123"))
                .role(Role.CUSTOMER)
                .build());

        // Create Medical Stores
        MedicalStore store1 = storeRepository.save(MedicalStore.builder()
                .name("Sharma Pharmacy")
                .location("MG Road, Mumbai")
                .owner(medTeam1)
                .build());

        MedicalStore store2 = storeRepository.save(MedicalStore.builder()
                .name("City Medical Store")
                .location("Linking Road, Delhi")
                .owner(medTeam2)
                .build());

        MedicalStore store3 = storeRepository.save(MedicalStore.builder()
                .name("HealthPlus Pharmacy")
                .location("Brigade Road, Bangalore")
                .owner(admin)
                .build());

        // Create Medicines
        List<Medicine> medicines = List.of(
                Medicine.builder().name("Paracetamol 500mg").description("Pain reliever and fever reducer").price(new BigDecimal("25.00")).stock(500).category("Pain Relief").manufacturer("Sun Pharma").medicalStore(store1).build(),
                Medicine.builder().name("Paracetamol 500mg").description("Pain reliever and fever reducer").price(new BigDecimal("22.00")).stock(300).category("Pain Relief").manufacturer("Cipla").medicalStore(store2).build(),
                Medicine.builder().name("Paracetamol 500mg").description("Pain reliever and fever reducer").price(new BigDecimal("28.00")).stock(200).category("Pain Relief").manufacturer("Dr. Reddy").medicalStore(store3).build(),
                Medicine.builder().name("Amoxicillin 250mg").description("Antibiotic for bacterial infections").price(new BigDecimal("85.00")).stock(150).category("Antibiotic").manufacturer("Sun Pharma").medicalStore(store1).build(),
                Medicine.builder().name("Amoxicillin 250mg").description("Antibiotic for bacterial infections").price(new BigDecimal("79.00")).stock(200).category("Antibiotic").manufacturer("Cipla").medicalStore(store2).build(),
                Medicine.builder().name("Metformin 500mg").description("Diabetes medication").price(new BigDecimal("45.00")).stock(400).category("Diabetes").manufacturer("USV").medicalStore(store1).build(),
                Medicine.builder().name("Atorvastatin 10mg").description("Cholesterol lowering medication").price(new BigDecimal("120.00")).stock(250).category("Cardiovascular").manufacturer("Sun Pharma").medicalStore(store2).build(),
                Medicine.builder().name("Omeprazole 20mg").description("Reduces stomach acid").price(new BigDecimal("65.00")).stock(300).category("Gastro").manufacturer("Cipla").medicalStore(store1).build(),
                Medicine.builder().name("Cetirizine 10mg").description("Antihistamine for allergies").price(new BigDecimal("35.00")).stock(350).category("Allergy").manufacturer("Dr. Reddy").medicalStore(store3).build(),
                Medicine.builder().name("Aspirin 75mg").description("Blood thinner and pain reliever").price(new BigDecimal("18.00")).stock(600).category("Pain Relief").manufacturer("Bayer").medicalStore(store2).build(),
                Medicine.builder().name("Vitamin C 500mg").description("Immunity booster").price(new BigDecimal("55.00")).stock(500).category("Vitamins").manufacturer("Himalaya").medicalStore(store1).build(),
                Medicine.builder().name("Vitamin D3 1000IU").description("Bone health supplement").price(new BigDecimal("95.00")).stock(400).category("Vitamins").manufacturer("Sun Pharma").medicalStore(store3).build()
        );

        medicineRepository.saveAll(medicines);

        log.info("Data seeding complete!");
        log.info("Admin: admin@medicare.com / admin123");
        log.info("Medical Team: sharma@medicare.com / med123");
        log.info("Customer: john@example.com / customer123");
    }
}
