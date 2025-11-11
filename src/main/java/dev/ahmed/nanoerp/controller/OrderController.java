package dev.ahmed.nanoerp.controller;
import static dev.ahmed.nanoerp.constants.ApiConstants.*;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.stripe.exception.StripeException;
import org.springframework.http.ResponseEntity;
import dev.ahmed.nanoerp.dto.OrderResponse;
import dev.ahmed.nanoerp.dto.OrdersAndCheckoutResponse;
import dev.ahmed.nanoerp.dto.OrderItemsResponse;
import dev.ahmed.nanoerp.dto.OrderRequest;
import dev.ahmed.nanoerp.service.OrderService;


@RestController
@RequestMapping(ORDER_BASE)
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping(ORDER_BUYER_LIST)
    public ResponseEntity<List<OrderResponse>> getOrdersForBuyer() {
        List<OrderResponse> orders = orderService.getAllOrdersForBuyer();
        return ResponseEntity.ok(orders);
    }

    @GetMapping(ORDER_SELLER_STORE_LIST)
    public ResponseEntity<List<OrderResponse>> getOrdersForSellerByStore(@PathVariable("storeId") Long storeId) {
        List<OrderResponse> orders = orderService.getAllOrderForSellerByStore(storeId);
        return ResponseEntity.ok(orders);
    }

    @GetMapping(ORDER_VIEW)
    public ResponseEntity<List<OrderItemsResponse>> getOrderItems(@PathVariable Long orderId) {
        List<OrderItemsResponse> order = orderService.getOrderItems(orderId);
        return ResponseEntity.ok(order);
    }

    @PostMapping(ORDER_CREATE)
    public ResponseEntity<OrdersAndCheckoutResponse> createOrder(@RequestBody @Valid OrderRequest request) throws StripeException {
        OrdersAndCheckoutResponse orders = orderService.createOrder(request);
        return ResponseEntity.ok(orders);
    }

    @PatchMapping(ORDER_UPDATE_STATUS)
    public ResponseEntity<Void> updateOrderStatus(@RequestBody OrderRequest request, @PathVariable("orderId") Long orderId) {
        orderService.updateOrderStatus(orderId, request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(ORDER_CANCEL)
    public ResponseEntity<Void> cancelOrder(@PathVariable("orderId") Long orderId, @RequestBody(required = false) List<Long> orderItemIdList) {
        orderService.cancelOrder(orderItemIdList, orderId);
        return ResponseEntity.noContent().build();
    }
}
