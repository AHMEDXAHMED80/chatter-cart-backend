package dev.ahmed.nanoerp.dto;

import java.math.BigDecimal;
import java.util.List;

public class CartResponse {
    
    private Long id;
    private Long ownerId;
    private List<CartItemsResponse> cartItems; // Use your existing CartItemsResponse class
    private BigDecimal TotalAmount;

    public CartResponse() {}

    public CartResponse(Long id, Long ownerId, List<CartItemsResponse> cartItems) {
        this.id = id;
        this.ownerId = ownerId;
        this.cartItems = cartItems;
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

    public List<CartItemsResponse> getCartItems() {
        return cartItems;
    }

    public void setCartItems(List<CartItemsResponse> cartItems) {
        this.cartItems = cartItems;
    }
        public void setTotalAmount(BigDecimal TotalAmount){
        this.TotalAmount = TotalAmount;
    }
    public  BigDecimal getTotalAmount(){
        return this.TotalAmount;
    }
}
