package dev.ahmed.nanoerp.mapper;

import java.util.List;

import dev.ahmed.nanoerp.dto.CheckoutResponse;
import dev.ahmed.nanoerp.dto.OrderResponse;
import dev.ahmed.nanoerp.dto.OrdersAndCheckoutResponse;

public class OrdersAndCheckoutMapper {
    public static OrdersAndCheckoutResponse toResponse(CheckoutResponse checkout, List<OrderResponse> orders) {
        OrdersAndCheckoutResponse r = new OrdersAndCheckoutResponse();

        r.setOrders(orders);
        r.setCheckout(checkout);

        return r;
    }
}
