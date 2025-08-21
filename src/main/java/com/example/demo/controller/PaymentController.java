package com.example.demo.controller;

import com.example.demo.model.CreditPurchase;
import com.example.demo.service.CreditPurchaseService;
import com.razorpay.RazorpayException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.exception.InvalidOperationException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired
    private CreditPurchaseService creditPurchaseService;

    // DTO for initiating a credit purchase
    static class InitiatePurchaseDto {
        public Long userId;
        public int creditsToPurchase;
        public double amountPaid;
        public String currency;
    }

    @PostMapping("/initiatePurchase")
    public ResponseEntity<CreditPurchase> initiatePurchase(@RequestBody InitiatePurchaseDto purchaseDto) {
        // --- Payment Gateway Integration Placeholder ---
        // In a real application, this is where you would integrate with a payment gateway (e.g., Stripe, PayPal).
        // You would typically send a request to the payment gateway, get a transaction ID,
        // and then record a PENDING purchase in your database.
        // The actual credit addition would happen via a webhook from the payment gateway upon successful payment.
        // ------------------------------------------------

        // For demonstration, we directly record as COMPLETED and add credits
        // In a real scenario, this would be called by a webhook after payment confirmation
        CreditPurchase purchase = creditPurchaseService.recordCreditPurchase(
                purchaseDto.userId,
                purchaseDto.creditsToPurchase,
                purchaseDto.amountPaid,
                purchaseDto.currency,
                "DEMO_TXN_" + System.currentTimeMillis() // Placeholder transaction ID
        );
        return new ResponseEntity<>(purchase, HttpStatus.CREATED);
    }

    // Endpoint for payment gateway webhooks (simulated)
    @PostMapping("/webhook/paymentConfirmed")
    public ResponseEntity<String> handlePaymentConfirmation(@RequestParam Long purchaseId, @RequestParam String transactionId) {
        creditPurchaseService.updateCreditPurchaseStatus(purchaseId, "COMPLETED", transactionId);
        return new ResponseEntity<>("Payment confirmed and credits added.", HttpStatus.OK);
    }

    @PostMapping("/createOrder")
    public ResponseEntity<String> createOrder(@RequestBody Map<String, Object> data) {
        double amount = Double.parseDouble(data.get("amount").toString());
        try {
            String orderId = creditPurchaseService.createRazorpayOrder(amount, "INR");
            return new ResponseEntity<>(orderId, HttpStatus.OK);
        } catch (RazorpayException e) {
            return new ResponseEntity<>("Error creating Razorpay order", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}