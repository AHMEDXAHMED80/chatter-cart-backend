package dev.ahmed.nanoerp.controller;
import static dev.ahmed.nanoerp.constants.ApiConstants.CART_BASE;
import static dev.ahmed.nanoerp.constants.ApiConstants.CART_REMOVE_ITEM;
import static dev.ahmed.nanoerp.constants.ApiConstants.CART_UPDATE_ITEM;
import static dev.ahmed.nanoerp.constants.ApiConstants.CART_VIEW;
import static dev.ahmed.nanoerp.constants.ApiConstants.CART_ITEM_TOTAL;
import java.math.BigDecimal;
import java.util.List;
import static dev.ahmed.nanoerp.constants.ApiConstants.CART_ADD_ITEM;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import dev.ahmed.nanoerp.dto.CartItemsRequest;
import dev.ahmed.nanoerp.dto.CartItemsResponse;
import dev.ahmed.nanoerp.dto.CartResponse;
import dev.ahmed.nanoerp.service.CartService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController
@RequestMapping(CART_BASE)
public class CartController {


    private CartService cartService;
    public CartController(CartService cartService) {
        this.cartService = cartService;
    }


    @GetMapping(CART_VIEW)
    public ResponseEntity<CartResponse> getCart(){ 
        CartResponse cart = cartService.getCart();
        return ResponseEntity.ok(cart);
    }


    @PostMapping(CART_ADD_ITEM)
    public ResponseEntity<CartItemsResponse> addItemTocart(@PathVariable("cartId") Long cartId, @RequestBody CartItemsRequest request) {
        CartItemsResponse cartitem = cartService.addItemToCart(cartId, request);
        return ResponseEntity.ok(cartitem);
    }


    @PatchMapping(CART_UPDATE_ITEM)
    public ResponseEntity<CartItemsResponse> updateItemInCart(@PathVariable("cartId") Long cartId, @PathVariable("cartItemId") Long cartItemId, @RequestBody CartItemsRequest request) {
        CartItemsResponse updated = cartService.editItemInCart(cartId, cartItemId, request);
        return ResponseEntity.ok(updated);
    }


    @DeleteMapping(CART_REMOVE_ITEM)
    public ResponseEntity<Void> deleteCartItem(@PathVariable("cartId") Long cartId, @PathVariable("cartItemId") Long cartItemId){
        cartService.deleteItemInCart(cartId, cartItemId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(CART_ITEM_TOTAL)    
    public ResponseEntity<BigDecimal> getTotalCartItemsTotal(@PathVariable("cartId") Long cartId, @PathVariable("cartItemsId") List <Long> cartItemsId ){
        BigDecimal totalCart = cartService.getCartTotal(cartId, cartItemsId);
        return ResponseEntity.ok(totalCart);
    }


}
