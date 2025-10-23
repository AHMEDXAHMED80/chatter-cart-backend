package dev.ahmed.nanoerp.mapper;

import dev.ahmed.nanoerp.dto.CartItemsResponse;
import dev.ahmed.nanoerp.model.CartItems;

public class CartItemsMapper {
    public static CartItemsResponse toResponse(CartItems ci) {
        CartItemsResponse r = new CartItemsResponse();
        r.setId(ci.getId());
        if (ci.getCart() != null) {
            r.setCartId(ci.getCart().getId());
        }
        r.setProductId(ci.getProduct().getId());
        r.setQuantity(ci.getQuantity());
        return r;
    }
}
