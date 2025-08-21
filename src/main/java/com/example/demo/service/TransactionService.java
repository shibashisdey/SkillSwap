package com.example.demo.service;

import com.example.demo.model.Transaction;
import com.example.demo.model.User;
import com.example.demo.model.TransactionStatus;
import com.example.demo.repository.TransactionRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.exception.InsufficientCreditsException;

import java.sql.Timestamp;
import java.time.Instant;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private UserRepository userRepository;

    @Value("${platform.commission.percentage}")
    private int commissionPercentage;

    @Transactional
    public Transaction createEscrowTransaction(Long learnerId, Long teacherId, int courseFee, String description) {
        User learner = userRepository.findById(learnerId)
                .orElseThrow(() -> new ResourceNotFoundException("Learner not found with id " + learnerId));
        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id " + teacherId));
        User escrow = userRepository.findByEmail("escrow@skillswap.com")
                .orElseThrow(() -> new ResourceNotFoundException("Escrow user not found"));
        User platform = userRepository.findByEmail("platform@skillswap.com")
                .orElseThrow(() -> new ResourceNotFoundException("Platform user not found"));

        if (learner.getCredits() < courseFee) {
            throw new InsufficientCreditsException("Insufficient credits for this course.");
        }

        // Deduct course fee from learner
        learner.setCredits(learner.getCredits() - courseFee);
        userRepository.save(learner);

        // Calculate commission
        int commission = (courseFee * commissionPercentage) / 100;
        int teacherShare = courseFee - commission;

        // Transfer commission to platform
        platform.setCredits(platform.getCredits() + commission);
        userRepository.save(platform);

        // Transfer teacher's share to escrow
        escrow.setCredits(escrow.getCredits() + teacherShare);
        userRepository.save(escrow);

        // Create transaction
        Transaction transaction = new Transaction();
        transaction.setPayer(learner);
        transaction.setReceiver(teacher);
        transaction.setAmount(courseFee);
        transaction.setDescription(description);
        transaction.setStatus(TransactionStatus.PENDING);
        transaction.setTimestamp(Timestamp.from(Instant.now()));

        return transactionRepository.save(transaction);
    }

    @Transactional
    public void releaseEscrow(Long transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id " + transactionId));

        if (transaction.getStatus() != TransactionStatus.PENDING) {
            throw new IllegalStateException("Transaction is not in PENDING state.");
        }

        User teacher = transaction.getReceiver();
        User escrow = userRepository.findByEmail("escrow@skillswap.com")
                .orElseThrow(() -> new ResourceNotFoundException("Escrow user not found"));

        int teacherShare = transaction.getAmount() - (transaction.getAmount() * commissionPercentage) / 100;

        // Transfer teacher's share from escrow to teacher
        escrow.setCredits(escrow.getCredits() - teacherShare);
        teacher.setCredits(teacher.getCredits() + teacherShare);
        userRepository.save(escrow);
        userRepository.save(teacher);

        // Update transaction status
        transaction.setStatus(TransactionStatus.COMPLETED);
        transactionRepository.save(transaction);
    }

    @Transactional
    public void refundEscrow(Long transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id " + transactionId));

        if (transaction.getStatus() != TransactionStatus.PENDING) {
            throw new IllegalStateException("Transaction is not in PENDING state.");
        }

        User learner = transaction.getPayer();
        User escrow = userRepository.findByEmail("escrow@skillswap.com")
                .orElseThrow(() -> new ResourceNotFoundException("Escrow user not found"));
        User platform = userRepository.findByEmail("platform@skillswap.com")
                .orElseThrow(() -> new ResourceNotFoundException("Platform user not found"));

        int commission = (transaction.getAmount() * commissionPercentage) / 100;
        int teacherShare = transaction.getAmount() - commission;

        // Refund teacher's share from escrow to learner
        escrow.setCredits(escrow.getCredits() - teacherShare);
        learner.setCredits(learner.getCredits() + teacherShare);
        userRepository.save(escrow);
        userRepository.save(learner);

        // Refund commission from platform to learner
        platform.setCredits(platform.getCredits() - commission);
        learner.setCredits(learner.getCredits() + commission);
        userRepository.save(platform);
        userRepository.save(learner);

        // Update transaction status
        transaction.setStatus(TransactionStatus.REFUNDED);
        transactionRepository.save(transaction);
    }
}