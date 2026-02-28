package com.medicare.dto.response;

import com.medicare.entity.Order.OrderBuilder;
import com.medicare.entity.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;


@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Long id;
    private Long userId;
    private String userName;
    private Long medicalStoreId;
    private String medicalStoreName;
    private BigDecimal totalAmount;
    private OrderStatus status;
    private String address;
    private LocalDateTime createdAt;
    private List<OrderItemResponse> items;

    
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemResponse {
        private Long id;
        private Long medicineId;
        private String medicineName;
        private Integer quantity;
        private BigDecimal price;
        private BigDecimal subtotal;
        
		/**
		 * @return the id
		 */
		public Long getId() {
			return id;
		}
		/**
		 * @param id the id to set
		 */
		public void setId(Long id) {
			this.id = id;
		}
		/**
		 * @return the medicineId
		 */
		public Long getMedicineId() {
			return medicineId;
		}
		/**
		 * @param medicineId the medicineId to set
		 */
		public void setMedicineId(Long medicineId) {
			this.medicineId = medicineId;
		}
		/**
		 * @return the medicineName
		 */
		public String getMedicineName() {
			return medicineName;
		}
		/**
		 * @param medicineName the medicineName to set
		 */
		public void setMedicineName(String medicineName) {
			this.medicineName = medicineName;
		}
		/**
		 * @return the quantity
		 */
		public Integer getQuantity() {
			return quantity;
		}
		/**
		 * @param quantity the quantity to set
		 */
		public void setQuantity(Integer quantity) {
			this.quantity = quantity;
		}
		/**
		 * @return the price
		 */
		public BigDecimal getPrice() {
			return price;
		}
		/**
		 * @param price the price to set
		 */
		public void setPrice(BigDecimal price) {
			this.price = price;
		}
		/**
		 * @return the subtotal
		 */
		public BigDecimal getSubtotal() {
			return subtotal;
		}
		/**
		 * @param subtotal the subtotal to set
		 */
		public void setSubtotal(BigDecimal subtotal) {
			this.subtotal = subtotal;
		}
    }


	/**
	 * @return the id
	 */
	public Long getId() {
		return id;
	}


	/**
	 * @param id the id to set
	 */
	public void setId(Long id) {
		this.id = id;
	}


	/**
	 * @return the userId
	 */
	public Long getUserId() {
		return userId;
	}


	/**
	 * @param userId the userId to set
	 */
	public void setUserId(Long userId) {
		this.userId = userId;
	}


	/**
	 * @return the userName
	 */
	public String getUserName() {
		return userName;
	}


	/**
	 * @param userName the userName to set
	 */
	public void setUserName(String userName) {
		this.userName = userName;
	}


	/**
	 * @return the medicalStoreId
	 */
	public Long getMedicalStoreId() {
		return medicalStoreId;
	}


	/**
	 * @param medicalStoreId the medicalStoreId to set
	 */
	public void setMedicalStoreId(Long medicalStoreId) {
		this.medicalStoreId = medicalStoreId;
	}


	/**
	 * @return the medicalStoreName
	 */
	public String getMedicalStoreName() {
		return medicalStoreName;
	}


	/**
	 * @param medicalStoreName the medicalStoreName to set
	 */
	public void setMedicalStoreName(String medicalStoreName) {
		this.medicalStoreName = medicalStoreName;
	}


	/**
	 * @return the totalAmount
	 */
	public BigDecimal getTotalAmount() {
		return totalAmount;
	}


	/**
	 * @param totalAmount the totalAmount to set
	 */
	public void setTotalAmount(BigDecimal totalAmount) {
		this.totalAmount = totalAmount;
	}


	/**
	 * @return the status
	 */
	public OrderStatus getStatus() {
		return status;
	}


	/**
	 * @param status the status to set
	 */
	public void setStatus(OrderStatus status) {
		this.status = status;
	}


	/**
	 * @return the address
	 */
	public String getAddress() {
		return address;
	}


	/**
	 * @param address the address to set
	 */
	public void setAddress(String address) {
		this.address = address;
	}


	/**
	 * @return the createdAt
	 */
	public LocalDateTime getCreatedAt() {
		return createdAt;
	}


	/**
	 * @param createdAt the createdAt to set
	 */
	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}


	/**
	 * @return the items
	 */
	public List<OrderItemResponse> getItems() {
		return items;
	}


	/**
	 * @param items the items to set
	 */
	public void setItems(List<OrderItemResponse> items) {
		this.items = items;
	}

	
}
