package com.medicare.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class MedicalStoreRequest {

    @NotBlank(message = "Store name is required")
    private String name;

    @NotBlank(message = "Location is required")
    private String location;
}
