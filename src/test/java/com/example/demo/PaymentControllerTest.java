package com.example.demo;

import com.example.demo.model.User;
import com.example.demo.model.CreditPurchase;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.CreditPurchaseRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@AutoConfigureMockMvc
public class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CreditPurchaseRepository creditPurchaseRepository;

    @Test
    public void testHandlePaymentConfirmation() throws Exception {
        // Create a user
        User user = new User();
        user.setName("Test User");
        user.setEmail("test@example.com");
        user.setPassword("password");
        user.setEnabled(true);
        user.setCredits(0);
        userRepository.save(user);

        // Create a pending credit purchase
        CreditPurchase purchase = new CreditPurchase();
        purchase.setUser(user);
        purchase.setCreditsPurchased(100);
        purchase.setAmountPaid(10.0);
        purchase.setCurrency("USD");
        purchase.setStatus("PENDING");
        creditPurchaseRepository.save(purchase);

        // Simulate a payment confirmation webhook call
        mockMvc.perform(post("/api/payment/webhook/paymentConfirmed")
                .param("purchaseId", purchase.getId().toString())
                .param("transactionId", "test_transaction_id"))
                .andExpect(status().isOk());

        // Verify that the user's credit balance is updated correctly
        User updatedUser = userRepository.findById(user.getId()).get();
        assertThat(updatedUser.getCredits()).isEqualTo(100);
    }
}
