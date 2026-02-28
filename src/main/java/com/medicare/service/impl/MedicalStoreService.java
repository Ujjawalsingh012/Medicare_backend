package com.medicare.service.impl;

import com.medicare.dto.request.MedicalStoreRequest;
import com.medicare.dto.response.MedicalStoreResponse;
import com.medicare.entity.MedicalStore;
import com.medicare.entity.User;
import com.medicare.exception.ResourceNotFoundException;
import com.medicare.repository.MedicalStoreRepository;
import com.medicare.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicalStoreService {

    private final MedicalStoreRepository storeRepository;
    private final UserRepository userRepository;

    public MedicalStoreResponse createStore(Long ownerId, MedicalStoreRequest request) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", ownerId));

        MedicalStore store = MedicalStore.builder()
                .name(request.getName())
                .location(request.getLocation())
                .owner(owner)
                .build();

        return mapToResponse(storeRepository.save(store));
    }

    public List<MedicalStoreResponse> getAllStores() {
        return storeRepository.findByActiveTrue().stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public MedicalStoreResponse getStoreById(Long id) {
        return mapToResponse(storeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medical Store", id)));
    }

    public List<MedicalStoreResponse> getMyStores(Long ownerId) {
        return storeRepository.findByOwnerId(ownerId).stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public MedicalStoreResponse updateStore(Long id, MedicalStoreRequest request) {
        MedicalStore store = storeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medical Store", id));
        store.setName(request.getName());
        store.setLocation(request.getLocation());
        return mapToResponse(storeRepository.save(store));
    }

    private MedicalStoreResponse mapToResponse(MedicalStore store) {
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
