package dev.ahmed.nanoerp.service;

import dev.ahmed.nanoerp.dto.CheckoutResponse;
import dev.ahmed.nanoerp.dto.OrderItemsResponse;
import dev.ahmed.nanoerp.dto.OrderRequest;
import dev.ahmed.nanoerp.dto.OrderResponse;
import dev.ahmed.nanoerp.dto.OrdersAndCheckoutResponse;
import dev.ahmed.nanoerp.exception.DomainException;
import dev.ahmed.nanoerp.mapper.OrderItemsMapper;
import dev.ahmed.nanoerp.mapper.OrderMapper;
import dev.ahmed.nanoerp.mapper.OrdersAndCheckoutMapper;
import dev.ahmed.nanoerp.model.Cart;
import dev.ahmed.nanoerp.model.CartItems;
import dev.ahmed.nanoerp.model.Checkout;
import dev.ahmed.nanoerp.model.Order;
import dev.ahmed.nanoerp.model.OrderItems;
import dev.ahmed.nanoerp.model.Store;
import dev.ahmed.nanoerp.model.User;
import dev.ahmed.nanoerp.model.Order.OrderStatus;
import dev.ahmed.nanoerp.repository.CartItemsRepository;
import dev.ahmed.nanoerp.repository.CartRepository;
import dev.ahmed.nanoerp.repository.OrderItemsRepository;
import dev.ahmed.nanoerp.repository.OrderRepository;
import dev.ahmed.nanoerp.repository.StoreRepository;
import dev.ahmed.nanoerp.repository.UserRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final StoreService storeService;
    private final StoreRepository storeRepository;
    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final CartItemsRepository cartItemsRepository;
    private final OrderItemsRepository orderItemsRepository;
    private final StripePaymentService stripePaymentService;
    private final CheckoutService checkoutService;

    public OrderService(StoreService storeService,
                        OrderRepository orderRepository,
                        StoreRepository storeRepository,
                        UserRepository userRepository,
                        CartRepository cartRepository,
                        CartItemsRepository cartItemsRepository,
                        OrderItemsRepository orderItemsRepository,
                        StripePaymentService stripePaymentService,
                        CheckoutService checkoutService) {
        this.orderRepository = orderRepository;
        this.storeService = storeService;
        this.storeRepository = storeRepository;
        this.userRepository = userRepository;
        this.cartRepository = cartRepository;
        this.cartItemsRepository = cartItemsRepository;
        this.orderItemsRepository = orderItemsRepository;
        this.stripePaymentService=stripePaymentService;
        this.checkoutService = checkoutService;
    }

    public List<OrderResponse> getAllOrdersForBuyer() {
        User user = storeService.getCurrentUser();
        return orderRepository.findByBuyerId(user.getId())
                .stream()
                .map(OrderMapper::toResponse)
                .toList();
    }

    public List<OrderItemsResponse> getOrderItems(Long orderId) {
        User user = storeService.getCurrentUser();

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> DomainException.notFound("not found"));
        long storeOwner = order.getStore().getOwner().getId();

        List<OrderItems> orderItems = orderItemsRepository
                .findByOrderIdAndBuyerIdAndStoreOwnerId(orderId, user.getId(), storeOwner);

        return orderItems.stream()
                .map(OrderItemsMapper::toResponse)
                .toList();
    }

    public List<OrderResponse> getAllOrderForSellerByStore(Long storeId) {
        User user = storeService.getCurrentUser();
        return orderRepository.findBySellerIdAndStoreIdOrderByCreatedAtAsc(user.getId(), storeId)
                .stream()
                .map(OrderMapper::toResponse)
                .toList();
    }

    @Transactional
    public OrdersAndCheckoutResponse createOrder(OrderRequest request) throws StripeException {
        User buyer = storeService.getCurrentUser();
        List<Order> orders = new ArrayList<>();
        List<Long> cartItemIds = request.getCartItemIds();
        if (cartItemIds == null || cartItemIds.isEmpty()) {
            throw DomainException.validation("cart item ids required");
        }

        Cart cart = cartRepository.findByOwnerId(buyer.getId());
        if (cart == null) {
            throw DomainException.notFound("cart not found for user");
        }

        List<CartItems> allItems = cartItemIds.stream()
                .map(id -> cartItemsRepository.findByIdAndCartIdAndOwnerId(id, cart.getId(), buyer.getId())
                        .orElseThrow(() -> DomainException.notFound("cart item not found")))
                .collect(Collectors.toList());

        Map<Long, List<CartItems>> itemsByStore = allItems.stream()
                .collect(Collectors.groupingBy(ci -> ci.getProduct().getStore().getId()));

        List<OrderResponse> responses = new ArrayList<>();

        for (Map.Entry<Long, List<CartItems>> entry : itemsByStore.entrySet()) {
            Long storeId = entry.getKey();
            List<CartItems> items = new ArrayList<>(entry.getValue());

            Store store = storeRepository.findById(storeId)
                    .orElseThrow(() -> DomainException.notFound("store not found"));

            User seller = userRepository.findById(store.getOwner().getId())
                    .orElseThrow(() -> DomainException.notFound("user not found"));

            validateItemsBelongToStore(items, storeId);

            BigDecimal total = items.stream()
                    .map(ci -> ci.getProduct().getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            Order order = new Order();
            order.setBuyer(buyer);
            order.setSeller(seller);
            order.setStore(store);
            order.setTotalAmount(total);
            order.setStatus(OrderStatus.PENDING);

            Order savedOrder = orderRepository.save(order);

            List<OrderItems> orderItemsList = items.stream()
                    .map(ci -> toOrderItem(ci, savedOrder))
                    .collect(Collectors.toList());

            orderItemsRepository.saveAll(orderItemsList);
            savedOrder.setOrderItems(orderItemsList);
            cartItemsRepository.saveAll(items);
            orders.add(savedOrder);
        responses.add(OrderMapper.toResponse(savedOrder));
        }

        List<Long> orderIds = orders.stream()
                .map(Order::getId)
                .collect(Collectors.toList());
        Checkout checkout = checkoutService.createForOrder(orderIds);
        attachCheckoutToOrders(orders, checkout);
        CheckoutResponse stripe = checkoutService.initiatePayment(checkout);
        return OrdersAndCheckoutMapper.toResponse(stripe, responses);
    }

    private void attachCheckoutToOrders(List<Order> orders, Checkout checkout) {
        orders.forEach(
            order -> order.setCheckout(checkout)
        );

        orderRepository.saveAll(orders);
    }


    @Transactional
    public void updateOrderStatus(Long orderId, OrderRequest request) {
        User user = storeService.getCurrentUser();
        Order order = orderRepository.findByIdAndSellerId(orderId, user.getId())
                .orElseThrow(() -> DomainException.notFound("order not found"));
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
            order.setStatus(OrderStatus.CANCELLED);
            orderRepository.save(order);
            return;
        }
        if (orderItemIdList != null) {
            List<OrderItems> items = orderItemsRepository.findByIdInAndOrder_Buyer_Id(orderItemIdList, user.getId());
            orderItemsRepository.deleteAll(items);
        }
    }

    private void validateItemsBelongToStore(List<CartItems> items, Long storeId) {
        items.forEach(ci -> {
            if (!ci.getProduct().getStore().getId().equals(storeId)) {
                throw DomainException.forbidden("cart item doesn't belong to this store");
            }
        });
    }

    private OrderItems toOrderItem(CartItems cartItem, Order order) {
        OrderItems oi = new OrderItems();
        oi.setOrder(order);
        oi.setProduct(cartItem.getProduct());
        oi.setQuantity(cartItem.getQuantity());
        oi.setProductName(cartItem.getProduct().getName());
        oi.setUnitPrice(cartItem.getProduct().getPrice());
        oi.setLineTotal(cartItem.getProduct().getPrice()
                .multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        return oi;
    }
}
