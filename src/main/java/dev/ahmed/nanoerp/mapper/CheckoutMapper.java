package dev.ahmed.nanoerp.mapper;
import java.util.List;
import java.util.Objects;
import java.util.Collections;
import java.util.stream.Collectors;

import dev.ahmed.nanoerp.dto.CheckoutResponse;
import dev.ahmed.nanoerp.model.Checkout;
import dev.ahmed.nanoerp.model.Order;

public class CheckoutMapper {
    public static CheckoutResponse toResponse(Checkout checkout){
        CheckoutResponse r = new CheckoutResponse();

        r.setCheckoutId(checkout.getId());
        
        List<Long> orderIds = Objects.requireNonNullElse(checkout.getOrders(), Collections.emptyList())
            .stream()
            .map(o -> ((Order) o).getId())
            .collect(Collectors.toList());

        r.setOrderIds(orderIds);
        r.setPaymentIntentId(checkout.getPayment().getStripePaymentIntentId());
        r.setStatus(checkout.getStatus().name());
        r.setTotalAmount(checkout.getTotalPayment());
        r.setCreatedAt(checkout.getCreatedAt());
        return r;
    }
}
