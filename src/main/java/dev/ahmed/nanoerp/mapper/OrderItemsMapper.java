package dev.ahmed.nanoerp.mapper;

import dev.ahmed.nanoerp.dto.OrderItemsResponse;
import dev.ahmed.nanoerp.model.OrderItems;

public class OrderItemsMapper {


    public static OrderItemsResponse toResponse(OrderItems oi){
        OrderItemsResponse r =  new OrderItemsResponse();

        r.setProductId(oi.getProduct().getId());
        r.setProductName(oi.getProductName());
        r.setQuantity(oi.getQuantity());
        r.setUnitPrice(oi.getUnitPrice());
        r.setLineTotal(oi.getLineTotal());
        return r;
        
    }
    
    
    
}
