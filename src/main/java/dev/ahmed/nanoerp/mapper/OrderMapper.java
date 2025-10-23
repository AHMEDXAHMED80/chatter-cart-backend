package dev.ahmed.nanoerp.mapper;

import java.util.stream.Collectors;
import dev.ahmed.nanoerp.dto.OrderResponse;
import dev.ahmed.nanoerp.model.Order;

public class OrderMapper {
    public static OrderResponse toResponse(Order o){
        OrderResponse r = new OrderResponse();

        r.setOrderId(o.getId());
        r.setBuyerId(o.getBuyer().getId());
        r.setSellerId(o.getSeller().getId());
        r.setStoreId(o.getStore().getId());
        r.setCreatedAt(o.getCreatedAt());
        r.setTotalAmount(o.getTotalAmount());
        r.setStatus(o.getStatus().name());
        r.setItems(
            o.getOrderItems().stream()
                .map(OrderItemsMapper::toResponse).collect(Collectors.toSet())
        );

        return r;
    }
}
