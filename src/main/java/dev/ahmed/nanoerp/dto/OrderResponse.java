package dev.ahmed.nanoerp.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;

public class OrderResponse {
	private Long orderId;
	private Long storeId;
	private Long sellerId;
	private Long buyerId;
	private Instant createdAt;
	private Set<CartItemsResponse> items;
	private BigDecimal totalAmount;


    public Long getOrderId() {
		return orderId;
	}

	public void setOrderId(Long orderId) {
		this.orderId = orderId;
	}

	public Long getStoreId() {
		return storeId;
	}

	public void setStoreId(Long storeId) {
		this.storeId = storeId;
	}

	public Long getSellerId() {
		return sellerId;
	}

	public void setSellerId(Long sellerId) {
		this.sellerId = sellerId;
	}

	public Long getBuyerId() {
		return buyerId;
	}

	public void setBuyerId(Long buyerId) {
		this.buyerId = buyerId;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}

	public BigDecimal getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(BigDecimal totalAmount) {
		this.totalAmount = totalAmount;
	}

    public Set<CartItemsResponse> getItems() {
		return items;
	}

	public void setItems(Set<CartItemsResponse> items) {
		this.items = items;
	}
}
