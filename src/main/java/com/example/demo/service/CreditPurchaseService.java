package com.example.demo.service;

import com.example.demo.model.CreditPurchase;
import com.example.demo.model.User;
import com.example.demo.repository.CreditPurchaseRepository;
import com.example.demo.repository.UserRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.demo.exception.ResourceNotFoundException;

import java.sql.Timestamp;
import java.time.Instant;

@Service
public class CreditPurchaseService {

    @Autowired
    private CreditPurchaseRepository creditPurchaseRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;

    @Transactional
    public CreditPurchase recordCreditPurchase(Long userId, int creditsPurchased, double amountPaid, String currency, String paymentGatewayTransactionId) {
        // --- Payment Gateway Integration Placeholder ---
        // In a real application, this method would typically be called by a webhook from the payment gateway
        // after a successful payment confirmation. It ensures credits are added and the purchase is recorded.
        // ------------------------------------------------
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + userId));

        // Add credits to user's balance
        user.setCredits(user.getCredits() + creditsPurchased);
        userRepository.save(user);

        // Record the purchase
        CreditPurchase purchase = new CreditPurchase();
        purchase.setUser(user);
        purchase.setCreditsPurchased(creditsPurchased);
        purchase.setAmountPaid(amountPaid);
        purchase.setCurrency(currency);
        purchase.setPaymentGatewayTransactionId(paymentGatewayTransactionId);
        purchase.setStatus("COMPLETED"); // Assuming payment is already confirmed
        purchase.setPurchaseDate(Timestamp.from(Instant.now()));

        return creditPurchaseRepository.save(purchase);
    }

    // Method to handle pending purchases (e.g., after initiating payment, before confirmation)
    public CreditPurchase createPendingCreditPurchase(Long userId, int creditsPurchased, double amountPaid, String currency) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + userId));

        CreditPurchase purchase = new CreditPurchase();
        purchase.setUser(user);
        purchase.setCreditsPurchased(creditsPurchased);
        purchase.setAmountPaid(amountPaid);
        purchase.setCurrency(currency);
        purchase.setStatus("PENDING");
        purchase.setPurchaseDate(Timestamp.from(Instant.now()));

        return creditPurchaseRepository.save(purchase);
    }

    // Method to update status of a pending purchase (e.g., from webhook)
    @Transactional
    public CreditPurchase updateCreditPurchaseStatus(Long purchaseId, String newStatus, String transactionId) {
        CreditPurchase purchase = creditPurchaseRepository.findById(purchaseId)
                .orElseThrow(() -> new ResourceNotFoundException("Credit purchase record not found with id " + purchaseId));

        if (!"COMPLETED".equals(purchase.getStatus()) && "COMPLETED".equals(newStatus)) {
            User user = purchase.getUser();
            user.setCredits(user.getCredits() + purchase.getCreditsPurchased());
            userRepository.save(user);
        }

        purchase.setStatus(newStatus);
        purchase.setPaymentGatewayTransactionId(transactionId);

        return creditPurchaseRepository.save(purchase);
    }

    public String createRazorpayOrder(double amount, String currency) throws RazorpayException {
        RazorpayClient razorpayClient = new RazorpayClient(razorpayKeyId, razorpayKeySecret);
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amount * 100); // amount in the smallest currency unit
        orderRequest.put("currency", currency);
        orderRequest.put("receipt", "order_rcptid_11");

        Order order = razorpayClient.orders.create(orderRequest);
        return order.get("id");
    }
}
