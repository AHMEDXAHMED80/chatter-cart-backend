package dev.ahmed.nanoerp.controller;

import static dev.ahmed.nanoerp.constants.ApiConstants.STRIPE_BASE;
import static dev.ahmed.nanoerp.constants.ApiConstants.STRIPE_WEBHOOK;

import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import dev.ahmed.nanoerp.service.StripePaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(STRIPE_BASE)
public class StripeWebhookController {

    private final StripePaymentService stripePaymentService;

    public StripeWebhookController(StripePaymentService stripePaymentService) {
        this.stripePaymentService = stripePaymentService;
    }

    @PostMapping(STRIPE_WEBHOOK)
    public ResponseEntity<Void> handleWebhook(@RequestBody String payload,
                                              @RequestHeader("Stripe-Signature") String signatureHeader) {
        try {
            Event event = stripePaymentService.verifyWebhook(payload, signatureHeader);
            stripePaymentService.handlePaymentIntentEvent(event);
            return ResponseEntity.ok().build();
        } catch (SignatureVerificationException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}

