package dev.ahmed.nanoerp.service;

import dev.ahmed.nanoerp.dto.CartResponse;
import dev.ahmed.nanoerp.model.User;
import dev.ahmed.nanoerp.repository.CartRepository;
import dev.ahmed.nanoerp.repository.CartItemsRepository;
import dev.ahmed.nanoerp.repository.ProductsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CartServiceTest {
    // Add more tests for getCart, addItemToCart, editItemInCart, deleteItemInCart, getCartTotal as needed

    @Test
    void createDefaultCart_returnsNullForSeller() {
        User user = new User();
        user.setId(1L);
        user.setRole(User.Role.SELLER);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByOwnerId(1L)).thenReturn(null);
        assertNull(cartService.createDefaultCart(1L));
    }

    @Test
    void addItemToCart_throwsIfProductAlreadyInCart() {
        User user = new User(); user.setId(1L); user.setRole(User.Role.BUYER);
        when(storeService.getCurrentUser()).thenReturn(user);
        dev.ahmed.nanoerp.model.Cart cart = new dev.ahmed.nanoerp.model.Cart();
        cart.setId(1L); cart.setOwner(user);
        when(cartRepository.findByIdAndOwnerId(1L, 1L)).thenReturn(Optional.of(cart));
        when(cartItemsRepository.findByCartIdAndProductId(anyLong(), anyLong())).thenReturn(Optional.of(new dev.ahmed.nanoerp.model.CartItems()));
        dev.ahmed.nanoerp.dto.CartItemsRequest req = new dev.ahmed.nanoerp.dto.CartItemsRequest();
        req.setProductId(1L); req.setQuantity(1);
        Exception ex = assertThrows(dev.ahmed.nanoerp.exception.DomainException.class, () -> cartService.addItemToCart(1L, req));
        assertTrue(ex.getMessage().toLowerCase().contains("already in cart"));
    }

    @Test
    void addItemToCart_throwsIfProductNotFound() {
        User user = new User(); user.setId(1L); user.setRole(User.Role.BUYER);
        when(storeService.getCurrentUser()).thenReturn(user);
        dev.ahmed.nanoerp.model.Cart cart = new dev.ahmed.nanoerp.model.Cart();
        cart.setId(1L); cart.setOwner(user);
        when(cartRepository.findByIdAndOwnerId(1L, 1L)).thenReturn(Optional.of(cart));
        when(cartItemsRepository.findByCartIdAndProductId(anyLong(), anyLong())).thenReturn(Optional.empty());
        when(productsRepository.findById(anyLong())).thenReturn(Optional.empty());
        dev.ahmed.nanoerp.dto.CartItemsRequest req = new dev.ahmed.nanoerp.dto.CartItemsRequest();
        req.setProductId(1L); req.setQuantity(1);
        Exception ex = assertThrows(dev.ahmed.nanoerp.exception.DomainException.class, () -> cartService.addItemToCart(1L, req));
        assertTrue(ex.getMessage().toLowerCase().contains("can't find this product"));
    }

    @Test
    void addItemToCart_throwsIfInvalidQuantity() {
        User user = new User(); user.setId(1L); user.setRole(User.Role.BUYER);
        when(storeService.getCurrentUser()).thenReturn(user);
        dev.ahmed.nanoerp.model.Cart cart = new dev.ahmed.nanoerp.model.Cart();
        cart.setId(1L); cart.setOwner(user);
        when(cartRepository.findByIdAndOwnerId(1L, 1L)).thenReturn(Optional.of(cart));
        when(cartItemsRepository.findByCartIdAndProductId(anyLong(), anyLong())).thenReturn(Optional.empty());
        dev.ahmed.nanoerp.model.Product product = new dev.ahmed.nanoerp.model.Product();
        product.setId(1L); product.setStockQuantity(0);
        when(productsRepository.findById(anyLong())).thenReturn(Optional.of(product));
        dev.ahmed.nanoerp.dto.CartItemsRequest req = new dev.ahmed.nanoerp.dto.CartItemsRequest();
        req.setProductId(1L); req.setQuantity(2);
        Exception ex = assertThrows(dev.ahmed.nanoerp.exception.DomainException.class, () -> cartService.addItemToCart(1L, req));
        assertTrue(ex.getMessage().toLowerCase().contains("invalid qunaity"));
    }

    @Test
    void addItemToCart_throwsIfCartNotFound() {
        User user = new User(); user.setId(1L); user.setRole(User.Role.BUYER);
        when(storeService.getCurrentUser()).thenReturn(user);
        when(cartRepository.findByIdAndOwnerId(1L, 1L)).thenReturn(Optional.empty());
        dev.ahmed.nanoerp.dto.CartItemsRequest req = new dev.ahmed.nanoerp.dto.CartItemsRequest();
        req.setProductId(1L); req.setQuantity(1);
        Exception ex = assertThrows(dev.ahmed.nanoerp.exception.DomainException.class, () -> cartService.addItemToCart(1L, req));
        assertTrue(ex.getMessage().toLowerCase().contains("cart not found"));
    }

    @Test
    void editItemInCart_throwsIfCartItemNotFound() {
        User user = new User(); user.setId(1L); user.setRole(User.Role.BUYER);
        when(storeService.getCurrentUser()).thenReturn(user);
        when(cartItemsRepository.findByIdAndCartIdAndOwnerId(anyLong(), anyLong(), anyLong())).thenReturn(Optional.empty());
        dev.ahmed.nanoerp.dto.CartItemsRequest req = new dev.ahmed.nanoerp.dto.CartItemsRequest();
        req.setProductId(1L); req.setQuantity(1);
        Exception ex = assertThrows(dev.ahmed.nanoerp.exception.DomainException.class, () -> cartService.editItemInCart(1L, 1L, req));
        assertTrue(ex.getMessage().toLowerCase().contains("not found"));
    }

    @Test
    void editItemInCart_throwsIfProductNotFound() {
        User user = new User(); user.setId(1L); user.setRole(User.Role.BUYER);
        when(storeService.getCurrentUser()).thenReturn(user);
        dev.ahmed.nanoerp.model.CartItems cartItem = new dev.ahmed.nanoerp.model.CartItems();
        cartItem.setId(1L);
        when(cartItemsRepository.findByIdAndCartIdAndOwnerId(anyLong(), anyLong(), anyLong())).thenReturn(Optional.of(cartItem));
        when(productsRepository.findById(anyLong())).thenReturn(Optional.empty());
        dev.ahmed.nanoerp.dto.CartItemsRequest req = new dev.ahmed.nanoerp.dto.CartItemsRequest();
        req.setProductId(1L); req.setQuantity(1);
        Exception ex = assertThrows(dev.ahmed.nanoerp.exception.DomainException.class, () -> cartService.editItemInCart(1L, 1L, req));
        assertTrue(ex.getMessage().toLowerCase().contains("can't find this product"));
    }

    @Test
    void editItemInCart_throwsIfInvalidQuantity() {
        User user = new User(); user.setId(1L); user.setRole(User.Role.BUYER);
        when(storeService.getCurrentUser()).thenReturn(user);
        dev.ahmed.nanoerp.model.CartItems cartItem = new dev.ahmed.nanoerp.model.CartItems();
        cartItem.setId(1L);
        when(cartItemsRepository.findByIdAndCartIdAndOwnerId(anyLong(), anyLong(), anyLong())).thenReturn(Optional.of(cartItem));
        dev.ahmed.nanoerp.model.Product product = new dev.ahmed.nanoerp.model.Product();
        product.setId(1L); product.setStockQuantity(0);
        when(productsRepository.findById(anyLong())).thenReturn(Optional.of(product));
        dev.ahmed.nanoerp.dto.CartItemsRequest req = new dev.ahmed.nanoerp.dto.CartItemsRequest();
        req.setProductId(1L); req.setQuantity(2);
        Exception ex = assertThrows(dev.ahmed.nanoerp.exception.DomainException.class, () -> cartService.editItemInCart(1L, 1L, req));
        assertTrue(ex.getMessage().toLowerCase().contains("invalid qunaity"));
    }

    @Test
    void deleteItemInCart_throwsIfCartItemNotFound() {
        User user = new User(); user.setId(1L); user.setRole(User.Role.BUYER);
        when(storeService.getCurrentUser()).thenReturn(user);
        when(cartItemsRepository.findByIdAndCartIdAndOwnerId(anyLong(), anyLong(), anyLong())).thenReturn(Optional.empty());
        Exception ex = assertThrows(dev.ahmed.nanoerp.exception.DomainException.class, () -> cartService.deleteItemInCart(1L, 1L));
        assertTrue(ex.getMessage().toLowerCase().contains("not found"));
    }

    @Test
    void createDefaultCart_returnsCartResponse() {
        User user = new User(); user.setId(1L); user.setRole(User.Role.BUYER);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cartRepository.findByOwnerId(1L)).thenReturn(null);
        when(cartRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        CartResponse response = cartService.createDefaultCart(1L);
        assertNotNull(response);
    }

    @Test
    void createDefaultCart_returnsExistingCartWhenPresent() {
        User user = new User();
        user.setId(2L);
        user.setRole(User.Role.BUYER);
        dev.ahmed.nanoerp.model.Cart existing = new dev.ahmed.nanoerp.model.Cart();
        existing.setId(7L);
        existing.setOwner(user);

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(cartRepository.findByOwnerId(2L)).thenReturn(existing);

        CartResponse response = cartService.createDefaultCart(2L);

        assertNotNull(response);
        assertEquals(7L, response.getId());
        verify(cartRepository, never()).save(any());
        verifyNoInteractions(storeService);
    }

    @Test
    void getCart_returnsCartResponse() {
        User user = new User(); user.setId(1L); user.setRole(User.Role.BUYER);
        when(storeService.getCurrentUser()).thenReturn(user);
        // Mock cart and its items
        dev.ahmed.nanoerp.model.Cart cart = new dev.ahmed.nanoerp.model.Cart();
        cart.setId(1L);
        cart.setOwner(user);
        cart.setItems(new ArrayList<>());
        when(cartRepository.findCartWithItemsAndProducts(1L)).thenReturn(cart);
        assertDoesNotThrow(() -> cartService.getCart());
    }

    @Test
    void addItemToCart_returnsCartItemsResponse() {
        User user = new User(); user.setId(1L); user.setRole(User.Role.BUYER);
        when(storeService.getCurrentUser()).thenReturn(user);
        dev.ahmed.nanoerp.model.Cart cart = new dev.ahmed.nanoerp.model.Cart();
        cart.setId(1L);
        cart.setOwner(user);
        cart.setItems(new ArrayList<>());
        when(cartRepository.findByIdAndOwnerId(1L, 1L)).thenReturn(Optional.of(cart));
        when(cartItemsRepository.findByCartIdAndProductId(anyLong(), anyLong())).thenReturn(Optional.empty());
        dev.ahmed.nanoerp.model.Product product = new dev.ahmed.nanoerp.model.Product();
        product.setId(1L);
        product.setStockQuantity(10); // Set stock quantity to avoid NPE
        when(productsRepository.findById(anyLong())).thenReturn(Optional.of(product));
        when(cartItemsRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        dev.ahmed.nanoerp.dto.CartItemsRequest req = new dev.ahmed.nanoerp.dto.CartItemsRequest();
        req.setProductId(1L); req.setQuantity(1);
        assertDoesNotThrow(() -> cartService.addItemToCart(1L, req));
    }

    @Test
    void editItemInCart_returnsCartItemsResponse() {
        User user = new User(); user.setId(1L); user.setRole(User.Role.BUYER);
        when(storeService.getCurrentUser()).thenReturn(user);
        dev.ahmed.nanoerp.model.Cart cart = new dev.ahmed.nanoerp.model.Cart();
        cart.setId(1L);
        cart.setOwner(user);
        dev.ahmed.nanoerp.model.CartItems cartItem = new dev.ahmed.nanoerp.model.CartItems();
        cartItem.setId(1L); cartItem.setCart(cart);
        dev.ahmed.nanoerp.model.Product product = new dev.ahmed.nanoerp.model.Product();
        product.setId(1L);
        product.setStockQuantity(10); // Set stock quantity
        cartItem.setProduct(product);
        when(cartItemsRepository.findByIdAndCartIdAndOwnerId(anyLong(), anyLong(), anyLong())).thenReturn(Optional.of(cartItem));
        when(productsRepository.findById(anyLong())).thenReturn(Optional.of(product));
        when(cartItemsRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        dev.ahmed.nanoerp.dto.CartItemsRequest req = new dev.ahmed.nanoerp.dto.CartItemsRequest();
        req.setProductId(1L);
        req.setQuantity(2);
        assertDoesNotThrow(() -> cartService.editItemInCart(1L, 1L, req));
    }

    @Test
    void deleteItemInCart_executesWithoutException() {
        User user = new User(); user.setId(1L); user.setRole(User.Role.BUYER);
        when(storeService.getCurrentUser()).thenReturn(user);
        dev.ahmed.nanoerp.model.Cart cart = new dev.ahmed.nanoerp.model.Cart();
        cart.setId(1L);
        cart.setOwner(user);
        dev.ahmed.nanoerp.model.CartItems cartItem = new dev.ahmed.nanoerp.model.CartItems();
        cartItem.setId(1L); cartItem.setCart(cart);
        when(cartItemsRepository.findByIdAndCartIdAndOwnerId(anyLong(), anyLong(), anyLong())).thenReturn(Optional.of(cartItem));
        doNothing().when(cartItemsRepository).delete(any());
        assertDoesNotThrow(() -> cartService.deleteItemInCart(1L, 1L));
    }

    @Test
    void getCartTotal_returnsBigDecimal() {
        User user = new User(); user.setId(1L); user.setRole(User.Role.BUYER);
        when(storeService.getCurrentUser()).thenReturn(user);
        when(cartRepository.getCartTotalForItems(anyLong(), anyList())).thenReturn(java.math.BigDecimal.TEN);
        assertDoesNotThrow(() -> cartService.getCartTotal(1L, List.of(1L)));
    }
    @Mock CartRepository cartRepository;
        @Mock dev.ahmed.nanoerp.repository.UserRepository userRepository;
    @Mock StoreService storeService;
    @Mock CartItemsRepository cartItemsRepository;
    @Mock ProductsRepository productsRepository;
    @InjectMocks CartService cartService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // Add more tests for getCart, addItemToCart, editItemInCart, deleteItemInCart, getCartTotal as needed
}
