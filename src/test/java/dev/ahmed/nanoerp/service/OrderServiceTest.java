package dev.ahmed.nanoerp.service;

import dev.ahmed.nanoerp.dto.OrderRequest;
import dev.ahmed.nanoerp.dto.OrderResponse;
import dev.ahmed.nanoerp.dto.OrderItemsResponse;
import dev.ahmed.nanoerp.exception.DomainException;
import dev.ahmed.nanoerp.mapper.OrderItemsMapper;
import dev.ahmed.nanoerp.mapper.OrderMapper;
import dev.ahmed.nanoerp.model.*;
import dev.ahmed.nanoerp.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderServiceTest {
    @Mock OrderRepository orderRepository;
    @Mock StoreService storeService;
    @Mock StoreRepository storeRepository;
    @Mock UserRepository userRepository;
    @Mock CartRepository cartRepository;
    @Mock CartItemsRepository cartItemsRepository;
    @Mock OrderItemsRepository orderItemsRepository;
    @InjectMocks OrderService orderService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAllOrdersForBuyer_returnsOrderResponses() {
        User user = new User(); user.setId(1L);
        when(storeService.getCurrentUser()).thenReturn(user);
        when(orderRepository.findByBuyerId(1L)).thenReturn(Collections.emptyList());
        List<OrderResponse> result = orderService.getAllOrdersForBuyer();
        assertNotNull(result);
    }

    @Test
    void getOrderItems_notFound_throwsException() {
        when(orderRepository.findById(anyLong())).thenReturn(Optional.empty());
        when(storeService.getCurrentUser()).thenReturn(new User());
        assertThrows(DomainException.class, () -> orderService.getOrderItems(1L));
    }

    // Add more tests for MakeOrder, updateOrderStatus, cancelOrder as needed

    @Test
    void makeOrder_throwsIfCartItemsIdsNullOrEmpty() {
        Exception ex1 = assertThrows(DomainException.class, () -> orderService.MakeOrder(null));
        assertTrue(ex1.getMessage().toLowerCase().contains("cart item ids required"));
        Exception ex2 = assertThrows(DomainException.class, () -> orderService.MakeOrder(Collections.emptyList()));
        assertTrue(ex2.getMessage().toLowerCase().contains("cart item ids required"));
    }

    @Test
    void makeOrder_throwsIfCartNotFound() {
        User user = new User(); user.setId(1L);
        when(storeService.getCurrentUser()).thenReturn(user);
        when(cartRepository.findByOwnerId(1L)).thenReturn(null);
        Exception ex = assertThrows(DomainException.class, () -> orderService.MakeOrder(List.of(1L)));
        assertTrue(ex.getMessage().toLowerCase().contains("cart not found"));
    }

    @Test
    void getAllOrderForSellerByStore_returnsOrderResponses() {
        User user = new User(); user.setId(1L);
        when(storeService.getCurrentUser()).thenReturn(user);
        when(orderRepository.findBySellerIdAndStoreIdOrderByCreatedAtAsc(anyLong(), anyLong())).thenReturn(Collections.emptyList());
        assertNotNull(orderService.getAllOrderForSellerByStore(1L));
    }


    @Test
    void updateOrderStatus_doesNotThrowIfStatusNull() {
    User user = new User(); user.setId(1L);
    when(storeService.getCurrentUser()).thenReturn(user);
    Order order = new Order();
    order.setId(1L);
    when(orderRepository.findByIdAndSellerId(anyLong(), anyLong())).thenReturn(Optional.of(order));
    OrderRequest req = new OrderRequest();
    req.setStatus(null);
    assertDoesNotThrow(() -> orderService.updateOrderStatus(1L, req));
    }

    @Test
    void updateOrderStatus_updatesStatus() {
    User user = new User(); user.setId(1L);
    when(storeService.getCurrentUser()).thenReturn(user);
    Order order = new Order();
    order.setId(1L);
    when(orderRepository.findByIdAndSellerId(anyLong(), anyLong())).thenReturn(Optional.of(order));
    OrderRequest req = new OrderRequest();
    req.setStatus("SHIPPED");
    assertDoesNotThrow(() -> orderService.updateOrderStatus(1L, req));
    }

    @Test
    void cancelOrder_throwsIfBothNull() {
        Exception ex = assertThrows(DomainException.class, () -> orderService.cancelOrder(null, null));
        assertTrue(ex.getMessage().toLowerCase().contains("validation error"));
    }


    @Test
    void cancelOrder_withOrderId_orderNotFoundThrows() {
        User user = new User(); user.setId(1L);
        when(storeService.getCurrentUser()).thenReturn(user);
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());
        Exception ex = assertThrows(DomainException.class, () -> orderService.cancelOrder(null, 1L));
        assertTrue(ex.getMessage().toLowerCase().contains("order not found"));
    }

    @Test
    void cancelOrder_withOrderId_success() {
    User user = new User(); user.setId(1L);
    when(storeService.getCurrentUser()).thenReturn(user);
    Order order = new Order(); order.setId(1L);
    when(orderRepository.findByIdAndBuyerId(anyLong(), anyLong())).thenReturn(Optional.of(order));
    assertDoesNotThrow(() -> orderService.cancelOrder(null, 1L));
    }

    @Test
    void cancelOrder_withOrderItemIdList() {
        User user = new User(); user.setId(1L);
        when(storeService.getCurrentUser()).thenReturn(user);
        OrderItems oi = new OrderItems(); oi.setId(1L);
        when(orderItemsRepository.findById(1L)).thenReturn(Optional.of(oi));
        assertDoesNotThrow(() -> orderService.cancelOrder(List.of(1L), null));
    }


    @Test
    void makeOrder_successMinimal() {
    User user = new User(); user.setId(1L);
    when(storeService.getCurrentUser()).thenReturn(user);
    Cart cart = new Cart(); cart.setId(1L); cart.setOwner(user);
    CartItems ci = new CartItems(); ci.setId(1L);
    Product p = new Product(); p.setId(1L); 
    p.setPrice(new java.math.BigDecimal("10.00"));
    Store s = new Store(); s.setId(1L); 
    User seller = new User(); seller.setId(2L); s.setOwner(seller);
    p.setStore(s); ci.setProduct(p);
    ci.setQuantity(1); ci.setCart(cart);
    cart.setItems(List.of(ci));
    when(cartRepository.findByOwnerId(1L)).thenReturn(cart);
    when(cartItemsRepository.findByIdAndCartIdAndOwnerId(eq(1L), eq(1L), eq(1L))).thenReturn(Optional.of(ci));
    when(storeRepository.findById(anyLong())).thenReturn(Optional.of(s));
    when(userRepository.findById(anyLong())).thenReturn(Optional.of(seller));
    Order orderSpy = spy(new Order());
    doReturn(new java.util.ArrayList<>()).when(orderSpy).getOrderItems();
    // Set required fields for OrderMapper
    orderSpy.setBuyer(user);
    orderSpy.setSeller(seller);
    orderSpy.setStore(s);
    orderSpy.setStatus(Order.OrderStatus.PENDING);
    when(orderRepository.save(any())).thenReturn(orderSpy);
    when(orderItemsRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
    when(cartItemsRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
    assertDoesNotThrow(() -> orderService.MakeOrder(List.of(1L)));
    }


}
