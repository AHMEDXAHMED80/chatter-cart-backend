package dev.ahmed.nanoerp.dto;

import java.util.List;

public class OrderRequest {
    private List<Long> cartItemIds;
    private String status;

    public List<Long> getCartItemIds() {
        return cartItemIds;
    }

    public void setCartItemIds(List<Long> cartItemIds) {
        this.cartItemIds = cartItemIds;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
