package dev.ahmed.nanoerp.service;

import java.math.BigDecimal;
import java.util.List;
import dev.ahmed.nanoerp.repository.CheckoutRepository;
import dev.ahmed.nanoerp.repository.OrderRepository;
import dev.ahmed.nanoerp.repository.PaymentRepository;
import dev.ahmed.nanoerp.dto.CheckoutResponse;
import dev.ahmed.nanoerp.exception.DomainException;
import dev.ahmed.nanoerp.mapper.CheckoutMapper;
import dev.ahmed.nanoerp.model.Checkout;
import dev.ahmed.nanoerp.model.Order;
import dev.ahmed.nanoerp.model.Payment;
import dev.ahmed.nanoerp.model.Checkout.CheckoutStatus;
import dev.ahmed.nanoerp.model.Order.OrderStatus;
import dev.ahmed.nanoerp.model.Payment.PaymentStatus;
import org.springframework.stereotype.Service;

import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;

@Service
public class CheckoutService {
    private final OrderRepository orderRepository;
    private final CheckoutRepository checkoutRepository;
    private final StoreService storeService;
    private final PaymentRepository paymentRepository;
    private final StripePaymentService stripePaymentService;

    public CheckoutService(OrderRepository orderRepository, CheckoutRepository checkoutRepository, StoreService storeService, PaymentRepository paymentRepository, StripePaymentService stripePaymentService) {
        this.orderRepository = orderRepository;
        this.checkoutRepository = checkoutRepository;
        this.storeService = storeService;
        this.paymentRepository = paymentRepository;
        this.stripePaymentService = stripePaymentService;
    }

    CheckoutResponse getCheckout(Long checkoutId){
        Checkout checkout = checkoutRepository.findById(checkoutId).orElseThrow(
            () -> DomainException.notFound("checkout not found")
        );

        return CheckoutMapper.toResponse(checkout);
    }
    
    Checkout createForOrder(List<Long> orderIds) {
        Checkout c = new Checkout();
        List<Order> orders = orderRepository.findAllById(orderIds);
        BigDecimal total = getCheckoutTotal(orders);
        validateOrders(orders, orderIds); // ensure none were missing and belong to current user
        c.setOrders(orders);
        c.setStatus(CheckoutStatus.PENDING);
        c.setTotalPayment(total);
        checkoutRepository.save(c);

        return c;
    }

    BigDecimal getCheckoutTotal(List<Order> orders) {
        return orders.stream()
            .map(Order::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<Order> validateOrders(List<Order> orders, List<Long> orderIds) {
    if (orderIds == null || orderIds.isEmpty()) {
        throw DomainException.validation("order ids required");
    }

    if (orders == null || orders.size() != orderIds.size()) {
        throw DomainException.notFound("one or more orders not found");
    }

    long currentUserId = storeService.getCurrentUser().getId();

    for (Order order : orders) {
        if (!orderIds.contains(order.getId())) {
            throw DomainException.validation("unexpected order id");
        }
        if (!order.getBuyer().getId().equals(currentUserId)) {
            throw DomainException.forbidden("order does not belong to user");
        }
        if (order.getStatus() != Order.OrderStatus.PENDING) {
            throw DomainException.conflict("order already processed");
        }
        if (order.getCheckout() != null) {
            throw DomainException.conflict("order already assigned to checkout");
        }
    }
        return orders;
    }


    void markPaid(String paymentIntentId){
        Checkout checkout = checkoutRepository.findByPaymentStripePaymentIntentId(paymentIntentId).orElseThrow(
            () -> DomainException.notFound("not found")
        );
        

        Payment payment = checkout.getPayment();

        if (payment == null) {
           throw DomainException.conflict("checkout missing payment");
        }
        checkout.setStatus(CheckoutStatus.PAID);
        payment.setPaymentStatus(PaymentStatus.PAID);
        payment.setFailureReason(null);
        
        checkout.getOrders().forEach(order -> order.setStatus(OrderStatus.PAID));
        paymentRepository.save(payment);
        checkoutRepository.save(checkout);
    }

    void markFailed(String paymentIntentId, String reason){
                Checkout checkout = checkoutRepository.findByPaymentStripePaymentIntentId(paymentIntentId).orElseThrow(
            () -> DomainException.notFound("not found")
        );

        Payment payment = checkout.getPayment();

        if (payment == null) {
           throw DomainException.conflict("checkout missing payment");
        }
        checkout.setStatus(CheckoutStatus.FAILED);
        payment.setPaymentStatus(PaymentStatus.FAILED);
        payment.setFailureReason(reason);
        
        checkout.getOrders().forEach(order -> order.setStatus(OrderStatus.PENDING));
        paymentRepository.save(payment);
        checkoutRepository.save(checkout);
    }

    public CheckoutResponse initiatePayment(Checkout checkout) throws StripeException{
        PaymentIntent stripe= stripePaymentService.createOrReusePaymentIntent(checkout);
        Payment payment= checkout.getPayment();
        if (payment == null) {
            payment = new Payment();
            payment.setAmount(checkout.getTotalPayment());
            payment.setPaymentStatus(PaymentStatus.PENDING);
            payment.setCheckout(checkout);
            checkout.setPayment(payment);
        }
        payment.setStripeClientSecret(stripe.getClientSecret());
        payment.setStripePaymentIntentId(stripe.getId());
        payment.setPaymentStatus(PaymentStatus.AUTHORIZING);
        payment.setFailureReason(null);
        checkoutRepository.save(checkout);
        paymentRepository.save(payment);
        return CheckoutMapper.toResponse(checkout);
    }

}
