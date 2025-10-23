package dev.ahmed.nanoerp.service;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import dev.ahmed.nanoerp.dto.OrderRequest;
import dev.ahmed.nanoerp.dto.OrderResponse;
import dev.ahmed.nanoerp.dto.OrderItemsResponse;
import dev.ahmed.nanoerp.exception.DomainException;
import dev.ahmed.nanoerp.mapper.OrderItemsMapper;
import dev.ahmed.nanoerp.mapper.OrderMapper;
import dev.ahmed.nanoerp.repository.CartRepository;
import dev.ahmed.nanoerp.repository.OrderItemsRepository;
import dev.ahmed.nanoerp.repository.OrderRepository;
import dev.ahmed.nanoerp.repository.StoreRepository;
import dev.ahmed.nanoerp.repository.UserRepository;
import dev.ahmed.nanoerp.repository.CartItemsRepository;
import dev.ahmed.nanoerp.model.Cart;
import dev.ahmed.nanoerp.model.CartItems;
import dev.ahmed.nanoerp.model.Order;
import dev.ahmed.nanoerp.model.OrderItems;
import dev.ahmed.nanoerp.model.User;
import dev.ahmed.nanoerp.model.Order.OrderStatus;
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
    OrderItemsRepository orderItemsRepository;
    public OrderService(StoreService storeService, OrderRepository orderRepository, StoreRepository storeRepository, UserRepository userRepository, CartRepository cartRepository, CartItemsRepository cartItemsRepository, OrderItemsRepository orderItemsRepository){
        this.orderRepository=orderRepository;
        this.storeService=storeService;
        this.storeRepository=storeRepository;
        this.userRepository=userRepository;
        this.cartRepository=cartRepository;
        this.cartItemsRepository=cartItemsRepository;
        this.orderItemsRepository=orderItemsRepository;
    }
    
    public List<OrderResponse> getAllOrdersForBuyer() {
            User user= storeService.getCurrentUser();
            return orderRepository.findByBuyerId(user.getId()).stream().map(OrderMapper::toResponse).toList();
    }
    
    public List<OrderItemsResponse> getOrderItems(Long orderId){
        User user = storeService.getCurrentUser();
        
        Order order = orderRepository.findById(orderId).orElseThrow(
            () -> DomainException.notFound("not found")
        );
        long storeOwner = order.getStore().getOwner().getId();

        List <OrderItems> orderitems = orderItemsRepository.findByOrderIdAndBuyerIdAndStoreOwnerId(orderId, user.getId(), storeOwner);

        return orderitems.stream().map(OrderItemsMapper::toResponse).toList();
    }
    

    public List <OrderResponse> getAllOrderForSellerByStore(Long storeId){
        User user= storeService.getCurrentUser();
        return orderRepository.findBySellerIdAndStoreIdOrderByCreatedAtAsc(user.getId(), storeId)
        .stream().map(OrderMapper::toResponse).toList();
    }


    @Transactional
    public List<OrderResponse> MakeOrder(List<Long> cartItemsIds){
        User buyer= storeService.getCurrentUser();
        if (cartItemsIds == null || cartItemsIds.isEmpty()) {
            throw DomainException.validation("cart item ids required");
        }
        Cart c = cartRepository.findByOwnerId(buyer.getId());
        if (c == null) {
            throw DomainException.notFound("cart not found for user");
        }
        
        List <CartItems> allItems = cartItemsIds.stream().map(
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
        order.setSeller(seller);
        order.setStore(store);
        order.setTotalAmount(total);
        order.setStatus(OrderStatus.PENDING);
        Order saved = orderRepository.save(order);

        List <OrderItems> orderItemsList = items.stream().map(ci -> {
            OrderItems oi = new OrderItems();
            oi.setOrder(order);
            oi.setProduct(ci.getProduct());
            oi.setQuantity(ci.getQuantity());
            oi.setProductName(ci.getProduct().getName());
            oi.setUnitPrice(ci.getProduct().getPrice());
            oi.setLineTotal(ci.getProduct().getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())));
            return oi;
        }).collect(Collectors.toList());

        orderItemsRepository.saveAll(orderItemsList);

        cartItemsRepository.saveAll(items);
        responses.add(OrderMapper.toResponse(saved));

        }
        return responses;
    }

    @Transactional
    public void updateOrderStatus(Long OrderId, OrderRequest request){
        User user = storeService.getCurrentUser();
        Order order = orderRepository.findByIdAndSellerId(OrderId, user.getId()).orElseThrow(
            () -> DomainException.notFound("order not found")
        );
        if (request.getStatus() != null) {
            order.setStatus(OrderStatus.valueOf(request.getStatus()));   
        }
        
    }

    public void cancelOrder(List<Long> orderItemIdList, Long orderId) {
        if (orderItemIdList == null && orderId == null) {
            throw DomainException.validation("validation error");
        }
        User user = storeService.getCurrentUser();
        if (orderId != null) {
            Order order = orderRepository.findByIdAndBuyerId(orderId, user.getId())
                .orElseThrow(() -> DomainException.notFound("order not found"));
            order.setStatus(Order.OrderStatus.CANCELLED);
            orderRepository.save(order);
            return;
        }
        if (orderItemIdList != null) {
            List<OrderItems> items = orderItemsRepository.findByIdInAndOrder_Buyer_Id(orderItemIdList, user.getId());
            orderItemsRepository.deleteAll(items);
        }
    }



}
