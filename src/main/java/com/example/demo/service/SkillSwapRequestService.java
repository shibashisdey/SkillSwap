package com.example.demo.service;

import com.example.demo.model.SkillSwapRequest;
import com.example.demo.model.SkillSwapStatus;
import com.example.demo.model.User;
import com.example.demo.repository.SkillSwapRequestRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.TransactionService;
import com.example.demo.model.Skill;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.exception.UnauthorizedActionException;
import com.example.demo.exception.InvalidOperationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.repository.SkillRepository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
public class SkillSwapRequestService {

    @Autowired
    private SkillSwapRequestRepository skillSwapRequestRepository;
    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionService transactionService;

    @Transactional
    public SkillSwapRequest createSkillSwapRequest(Long requesterId, Long responderId, Long skillRequestedId, String skillOffered) {
        User requester = userRepository.findById(requesterId)
                .orElseThrow(() -> new ResourceNotFoundException("Requester not found with id " + requesterId));
        User responder = userRepository.findById(responderId)
                .orElseThrow(() -> new ResourceNotFoundException("Responder not found with id " + responderId));
        Skill skillRequested = skillRepository.findById(skillRequestedId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill requested not found with id " + skillRequestedId));

        // Create escrow transaction
        transactionService.createEscrowTransaction(requesterId, responderId, skillRequested.getCreditCost(), "Course enrollment: " + skillRequested.getName());

        SkillSwapRequest request = new SkillSwapRequest();
        request.setRequester(requester);
        request.setResponder(responder);
        request.setSkillRequested(skillRequested);
        request.setSkillOffered(skillOffered);
        request.setStatus(SkillSwapStatus.PENDING);
        request.setCreatedAt(Timestamp.from(Instant.now()));
        request.setUpdatedAt(Timestamp.from(Instant.now()));

        return skillSwapRequestRepository.save(request);
    }

    public Optional<SkillSwapRequest> getSkillSwapRequestById(Long id) {
        return skillSwapRequestRepository.findById(id);
    }

    public List<SkillSwapRequest> getRequestsByRequester(User requester) {
        return skillSwapRequestRepository.findByRequester(requester);
    }

    public List<SkillSwapRequest> getRequestsByResponder(User responder) {
        return skillSwapRequestRepository.findByResponder(responder);
    }

    public SkillSwapRequest updateSkillSwapRequestStatus(Long requestId, SkillSwapStatus newStatus) {
        SkillSwapRequest request = skillSwapRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill Swap Request not found with id " + requestId));
        request.setStatus(newStatus);
        request.setUpdatedAt(Timestamp.from(Instant.now()));
        return skillSwapRequestRepository.save(request);
    }

    public void deleteSkillSwapRequest(Long id) {
        skillSwapRequestRepository.deleteById(id);
    }

    public List<SkillSwapRequest> getAllSkillSwapRequests() {
        return skillSwapRequestRepository.findAll();
    }

    @Transactional
    public SkillSwapRequest confirmTeacherCompletion(Long requestId, Long teacherId) {
        SkillSwapRequest request = skillSwapRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill Swap Request not found with id " + requestId));

        if (!request.getResponder().getId().equals(teacherId)) {
            throw new UnauthorizedActionException("Only the teacher can confirm completion.");
        }

        if (request.getStatus() == SkillSwapStatus.PENDING_TEACHER_CONFIRMATION) {
            request.setStatus(SkillSwapStatus.PENDING_LEARNER_CONFIRMATION);
            request.setUpdatedAt(Timestamp.from(Instant.now()));
            return skillSwapRequestRepository.save(request);
        } else {
            throw new InvalidOperationException("Invalid request status for teacher confirmation.");
        }
    }

    @Transactional
    public SkillSwapRequest confirmLearnerCompletion(Long requestId, Long learnerId) {
        SkillSwapRequest request = skillSwapRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill Swap Request not found with id " + requestId));

        if (!request.getRequester().getId().equals(learnerId)) {
            throw new UnauthorizedActionException("Only the learner can confirm completion.");
        }

        if (request.getStatus() == SkillSwapStatus.PENDING_LEARNER_CONFIRMATION) {
            // Release escrow
            transactionService.releaseEscrow(request.getId());

            request.setStatus(SkillSwapStatus.COMPLETED_CONFIRMED);
            request.setUpdatedAt(Timestamp.from(Instant.now()));
            return skillSwapRequestRepository.save(request);
        } else {
            throw new InvalidOperationException("Invalid request status for learner confirmation.");
        }
    }

    @Transactional
    public void refundSkillSwapRequest(Long requestId) {
        SkillSwapRequest request = skillSwapRequestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill Swap Request not found with id " + requestId));

        // Refund escrow
        transactionService.refundEscrow(request.getId());

        request.setStatus(SkillSwapStatus.REJECTED); // Or a new REFUNDED status
        request.setUpdatedAt(Timestamp.from(Instant.now()));
        skillSwapRequestRepository.save(request);
    }
}