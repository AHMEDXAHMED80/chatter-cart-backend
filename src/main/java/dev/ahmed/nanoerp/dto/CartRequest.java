package dev.ahmed.nanoerp.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.NotNull;


public class CartRequest {
    @NotNull
    private Long id;
    @NotNull
    private Long ownerId;  // Fixed naming convention
    @NotNull
    private List<CartItemsResponse> items;
    private BigDecimal TotalAmount;

    // Constructors
    public CartRequest() {}

    public CartRequest(Long id, Long ownerId, List<CartItemsResponse> items, BigDecimal TotalAmount) {
        this.id = id;
        this.ownerId = ownerId;
        this.items = items;
        this.TotalAmount=TotalAmount;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public List<CartItemsResponse> getItems() {
        return items;
    }

    public void setItems(List<CartItemsResponse> items) {
        this.items = items;
    }

    public void setTotalAmount(BigDecimal TotalAmount){
        this.TotalAmount = TotalAmount;
    }
    public  BigDecimal getTotalAmount(){
        return this.TotalAmount;
    }
    
}
