package dev.ahmed.nanoerp.dto;

import java.util.List;

public class OrdersAndCheckoutResponse {

    private List<OrderResponse> orders;
    private CheckoutResponse checkout;

    public List<OrderResponse> getOrders() {
        return orders;
    }

    public void setOrders(List<OrderResponse> orders) {
        this.orders = orders;
    }

    public CheckoutResponse getCheckout() {
        return checkout;
    }

    public void setCheckout(CheckoutResponse checkout) {
        this.checkout = checkout;
    }
}
