package com.example.demo.service;

import com.example.demo.repository.BlacklistedTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class BlacklistCleanupService {

    @Autowired
    private BlacklistedTokenRepository blacklistedTokenRepository;

    // Schedule to run every hour
    @Scheduled(fixedRate = 3600000) // 1 hour in milliseconds
    @Transactional
    public void cleanupExpiredBlacklistedTokens() {
        Instant now = Instant.now();
        blacklistedTokenRepository.findAll().forEach(token -> {
            if (token.getExpiryDate().isBefore(now)) {
                blacklistedTokenRepository.delete(token);
            }
        });
        // Alternatively, if using Spring Data JPA 2.x or higher, you can define a custom query:
        // blacklistedTokenRepository.deleteByExpiryDateBefore(now);
    }
}
