package dev.ahmed.nanoerp.service;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import dev.ahmed.nanoerp.dto.CartItemsRequest;
import dev.ahmed.nanoerp.dto.CartItemsResponse;
import dev.ahmed.nanoerp.dto.CartResponse;
import dev.ahmed.nanoerp.exception.DomainException;
import dev.ahmed.nanoerp.mapper.CartItemsMapper;
import dev.ahmed.nanoerp.mapper.CartMapper;
import dev.ahmed.nanoerp.model.User;
import dev.ahmed.nanoerp.model.Cart;
import dev.ahmed.nanoerp.model.CartItems;
import dev.ahmed.nanoerp.model.Product;
import dev.ahmed.nanoerp.repository.CartItemsRepository;
import dev.ahmed.nanoerp.repository.CartRepository;
import dev.ahmed.nanoerp.repository.ProductsRepository;
import dev.ahmed.nanoerp.repository.UserRepository;


@Service
public class CartService {

    
    private final StoreService storeService;
    private final CartRepository cartRepository;
    private final CartItemsRepository cartItemsRepository;
    private final ProductsRepository productsRepository;
    private final UserRepository userRepository;
    
    public CartService(CartRepository cartRepository, StoreService storeService, CartItemsRepository cartItemsRepository, ProductsRepository productsRepository, UserRepository userRepository) {
        this.cartRepository = cartRepository;
        this.storeService = storeService;
        this.cartItemsRepository=cartItemsRepository;
        this.productsRepository = productsRepository;
        this.userRepository=userRepository;
    }

    @Transactional
    public CartResponse getCart() {

        User currentUser = storeService.getCurrentUser();
        Cart cart = cartRepository.findCartWithItemsAndProducts(currentUser.getId());
        if (cart == null) {
            return createDefaultCart(currentUser.getId());
        }
        return CartMapper.toResponse(cart);
    }

    @Transactional
    public CartResponse createDefaultCart(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> DomainException.notFound("User not found"));
        Cart existingCart = cartRepository.findByOwnerId(user.getId());

        if (existingCart != null) {
            return CartMapper.toResponse(existingCart);
        }

        if (user.getRole() != User.Role.BUYER) {
            return null;
        }

        Cart cart = new Cart();
        cart.setOwner(user);
        cart.setTotalAmount(BigDecimal.ZERO);
        Cart savedCart = cartRepository.save(cart);
        user.setCart(savedCart);
        userRepository.save(user);
        return CartMapper.toResponse(savedCart);
    }

    @Transactional(readOnly = true)
    public BigDecimal getCartTotal(Long cartId, List <Long> cartItemsId){
        BigDecimal total = cartRepository.getCartTotalForItems(cartId, cartItemsId);
        return total != null ? total : BigDecimal.ZERO;
    }

    @Transactional
    public CartItemsResponse addItemToCart(Long cartId, CartItemsRequest request) {
        User currentUser = storeService.getCurrentUser();
        Cart cart = cartRepository.findByIdAndOwnerId(cartId, currentUser.getId())
            .orElseThrow(() -> DomainException.notFound("Cart not found or you do not own this cart"));
        if (cartItemsRepository.findByCartIdAndProductId(cartId, request.getProductId()).isPresent()) {
            throw DomainException.conflict("Product already in cart");
        }
        Product product = productsRepository.findById(request.getProductId())
            .orElseThrow(() -> DomainException.notFound("Can't find this product"));
        CartItems newItem = new CartItems();
        newItem.setCart(cart);
        newItem.setProduct(product);
        if (product.getStockQuantity() < request.getQuantity()) {
            throw DomainException.business("invalid qunaity");
        }
        newItem.setQuantity(request.getQuantity());
        cartItemsRepository.save(newItem);
    return CartItemsMapper.toResponse(newItem);
    }

    @Transactional
    public CartItemsResponse editItemInCart(Long cartId, Long cartItemId, CartItemsRequest request) {
        User currentUser = storeService.getCurrentUser();
        CartItems cartItem = cartItemsRepository.findByIdAndCartIdAndOwnerId(cartItemId, cartId, currentUser.getId())
            .orElseThrow(() -> DomainException.notFound("Cart Item Not Found or you do not own this item"));

             Product product = productsRepository.findById(request.getProductId())
            .orElseThrow(() -> DomainException.notFound("Can't find this product"));

            if (product.getStockQuantity() < request.getQuantity()) {
            throw DomainException.business("invalid qunaity");
        }
            
        cartItem.setQuantity(request.getQuantity());
        cartItemsRepository.save(cartItem);
        Cart cart = cartItem.getCart();
    return CartItemsMapper.toResponse(cartItem);
    }

    @Transactional
    public void deleteItemInCart(Long cartId, long cartItemId) {
        User currentUser = storeService.getCurrentUser();
        CartItems cartItem = cartItemsRepository.findByIdAndCartIdAndOwnerId(cartItemId, cartId, currentUser.getId())
            .orElseThrow(() -> DomainException.notFound("Cart Item Not Found or you do not own this item"));
        cartItemsRepository.delete(cartItem);
    }



}



