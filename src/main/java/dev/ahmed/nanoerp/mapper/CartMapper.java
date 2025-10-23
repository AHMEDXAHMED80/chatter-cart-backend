package dev.ahmed.nanoerp.mapper;

import java.util.List;

import dev.ahmed.nanoerp.dto.CartItemsResponse;
import dev.ahmed.nanoerp.dto.CartResponse;
import dev.ahmed.nanoerp.model.Cart;

public class CartMapper {
   
    public static CartResponse toResponse(Cart c) {
       
        CartResponse r = new CartResponse();

        r.setId(c.getId());
        r.setOwnerId(c.getOwner().getId());
        r.setTotalAmount(c.getTotalAmount());

        if (c.getItems() != null) {
            List<CartItemsResponse> cartItemsResponses = 
                c.getItems().stream().map(CartItemsMapper::toResponse)
                .toList();
            r.setCartItems(cartItemsResponses);
        }
        

        return r;
        
    }
}
