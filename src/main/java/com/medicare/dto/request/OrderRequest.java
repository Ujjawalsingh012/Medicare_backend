package com.medicare.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class OrderRequest {

    @NotNull(message = "Medical store ID is required")
    private Long medicalStoreId;

    private String address;
    
    private  Integer Quantity;

    @NotEmpty(message = "Order items are required")
    private List<OrderItemRequest> items;

    @Data
    public static class OrderItemRequest {
        @NotNull(message = "Medicine ID is required")
        private Long medicineId;

        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        private Integer quantity;

		public Integer getQuantity() {
			// TODO Auto-generated method stub
			return null;
		}
    }
}
