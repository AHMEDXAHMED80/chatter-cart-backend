package dev.ahmed.nanoerp.service;
import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.model.Refund;
import com.stripe.net.Webhook;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.param.RefundCreateParams;

import dev.ahmed.nanoerp.config.StripeConfig;
import dev.ahmed.nanoerp.exception.DomainException;
import dev.ahmed.nanoerp.repository.PaymentRepository;
import dev.ahmed.nanoerp.model.Checkout;
import dev.ahmed.nanoerp.model.Order;
import dev.ahmed.nanoerp.model.Payment;
import dev.ahmed.nanoerp.model.Payment.PaymentStatus;

@Service
public class StripePaymentService {
    private final PaymentRepository paymentRepository;
    private final StripeConfig stripeConfig;

    public StripePaymentService(PaymentRepository paymentRepository, StripeConfig stripeConfig){
        this.paymentRepository=paymentRepository;
        this.stripeConfig=stripeConfig;
    }
    public PaymentIntent createOrReusePaymentIntent(Checkout checkout) throws StripeException{
        // Create new payment intent
        PaymentIntentCreateParams params = buildCreateParams(checkout);
        PaymentIntent intent = PaymentIntent.create(params);
        
        return intent;
    }

    public PaymentIntentCreateParams buildCreateParams(Checkout checkout){
       long amountInFils = checkout.getTotalPayment().multiply(BigDecimal.valueOf(100)).longValueExact();
           return PaymentIntentCreateParams.builder()
        .setAmount(amountInFils)
        .setCurrency("aed")
        .putMetadata("orderId", checkout.getId().toString())
        .setAutomaticPaymentMethods(
            PaymentIntentCreateParams.AutomaticPaymentMethods.builder().setEnabled(true).build()
        )
        .build();
    }
      public Event verifyWebhook(String payload, String sigHeader) throws SignatureVerificationException {
            return Webhook.constructEvent(payload, sigHeader, stripeConfig.getWebhookSecret());
        }


    private void markPaid(Payment payment) {
        payment.setPaymentStatus(PaymentStatus.PAID);
        paymentRepository.save(payment);
    }

    private void markAuthorizing(Payment payment) {
        payment.setPaymentStatus(PaymentStatus.AUTHORIZED);
        paymentRepository.save(payment);
    }

    private void markFailed(Payment payment, PaymentIntent intent){
        payment.setPaymentStatus(PaymentStatus.FAILED);
        String error = intent.getLastPaymentError().getMessage();
        if (intent.getLastPaymentError() != null ) {
            payment.setFailureReason(error);
        }

        paymentRepository.save(payment);
    }

    public void handlePaymentIntentEvent(Event event){
        if (!(event.getDataObjectDeserializer().getObject().orElse(null) instanceof PaymentIntent intent)) {
            return;
        }
        
        paymentRepository.findByStripePaymentIntentId(intent.getId()).ifPresent(
            payment -> {
                switch (intent.getStatus()) {
                    case "succeeded" -> markPaid(payment);
                    case "processing", "requires_action" -> markAuthorizing(payment);
                    case "requires_payment_method", "canceled" -> markFailed(payment, intent);
                    default->{}
                }
            }
        );
    }

    public Refund refundParam(Order order) throws StripeException {

        Payment payment = paymentRepository.findByOrderId(order.getId())
            .orElseThrow(() -> DomainException.notFound("payment not found"));
        String intentId = payment.getStripePaymentIntentId();  // from Payment.java:38
        if (intentId== null) {
            throw DomainException.notFound("not found");            
        }
        PaymentIntent intent = PaymentIntent.retrieve(intentId);

        RefundCreateParams params = RefundCreateParams.builder()
                                    .setCharge(intent.getLatestCharge())
                                    .build();
        Refund refund = Refund.create(params);
        payment.setPaymentStatus(PaymentStatus.REFUNDED);
        return refund;
    }
}


