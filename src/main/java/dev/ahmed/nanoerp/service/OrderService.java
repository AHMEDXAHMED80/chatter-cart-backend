package dev.ahmed.nanoerp.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.ahmed.nanoerp.dto.OrderRequest;
import dev.ahmed.nanoerp.dto.OrderResponse;
import dev.ahmed.nanoerp.exception.DomainException;
import dev.ahmed.nanoerp.mapper.OrderMapper;
import dev.ahmed.nanoerp.repository.CartRepository;
import dev.ahmed.nanoerp.repository.OrderRepository;
import dev.ahmed.nanoerp.repository.StoreRepository;
import dev.ahmed.nanoerp.repository.UserRepository;
import dev.ahmed.nanoerp.repository.CartItemsRepository;
import dev.ahmed.nanoerp.model.Cart;
import dev.ahmed.nanoerp.model.CartItems;
import dev.ahmed.nanoerp.model.Order;
import dev.ahmed.nanoerp.model.User;
import dev.ahmed.nanoerp.model.Store;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderService {

    OrderRepository orderRepository;
    StoreService storeService;
    StoreRepository storeRepository;
    UserRepository userRepository;
    CartRepository cartRepository;
    CartItemsRepository cartItemsRepository;
    public OrderService(StoreService storeService, OrderRepository orderRepository, StoreRepository storeRepository, UserRepository userRepository, CartRepository cartRepository, CartItemsRepository cartItemsRepository){
        this.orderRepository=orderRepository;
        this.storeService=storeService;
        this.storeRepository=storeRepository;
        this.userRepository=userRepository;
        this.cartRepository=cartRepository;
        this.cartItemsRepository=cartItemsRepository;
    }
    
    public List<OrderResponse> getAllOrdersForBuyer() {
            User user= storeService.getCurrentUser();
            return orderRepository.findByBuyerId(user.getId()).stream().map(OrderMapper::toResponse).toList();
    }

    public List <OrderResponse> getAllOrderForSellerByStore(OrderRequest request){
        User user= storeService.getCurrentUser();
        return orderRepository.findBySellerIdAndStoreIdOrderByCreatedAtAsc(user.getId(), request.getStoreId())
        .stream().map(OrderMapper::toResponse).toList();
    }

    @Transactional
    public List<OrderResponse> MakeOrder(OrderRequest request){
        User buyer= storeService.getCurrentUser();
        if (request.getCartItemIds() == null || request.getCartItemIds().isEmpty()) {
            throw DomainException.validation("cart item ids required");
        }
        Cart c = cartRepository.findByOwnerId(buyer.getId());
        if (c == null) {
            throw DomainException.notFound("cart not found for user");
        }
        
        List <CartItems> allItems = request.getCartItemIds().stream().map(
            id->cartItemsRepository.findByIdAndCartIdAndOwnerId(id, c.getId(), buyer.getId()).orElseThrow(
                ()->DomainException.notFound("cart item not found")
            )
        ).toList();

        Map<Long, List<CartItems>> byStore = allItems.stream()
        .collect(Collectors.groupingBy(ci -> ci.getProduct().getStore().getId())
        
        );

        List <OrderResponse> responses = new ArrayList<>();

        for(Map.Entry<Long, List<CartItems>> entry : byStore.entrySet()){
            Long storeId = entry.getKey();

            List <CartItems> items = entry.getValue();

            List <Long> itemsIds = items.stream().map(CartItems::getId).toList();

            Store store = storeRepository.findById(storeId).orElseThrow(
                () -> DomainException.notFound("store not found")
            );

            User seller = userRepository.findById(store.getOwner().getId()).orElseThrow(
                () -> DomainException.notFound("user not found")
            );
            
            items.forEach(
                ci -> {
                        if (!ci.getProduct().getStore().getId().equals(storeId)) {
                            throw DomainException.forbidden("cart item don't belong to this store");
                        }
                }
            );

            // total of each store in the cart
            BigDecimal total = items.stream()
                .map(ci -> ci.getProduct().getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);



            Order order =  new Order();
            items.forEach(ci -> ci.setOrder(order));
            order.setBuyer(buyer);
            order.setOrderiItems(items);
            order.setSeller(seller);
            order.setStore(store);
            order.setTotalAmount(total);


            Order saved = orderRepository.save(order);
            // ensure items reference the managed Order instance and persist them explicitly
            items.forEach(ci -> ci.setOrder(saved));
            cartItemsRepository.saveAll(items);
            responses.add(OrderMapper.toResponse(saved));

        }
        return responses;
    }



}
