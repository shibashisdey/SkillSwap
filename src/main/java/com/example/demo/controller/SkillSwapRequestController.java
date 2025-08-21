package com.example.demo.controller;

import com.example.demo.model.SkillSwapRequest;
import com.example.demo.model.SkillSwapStatus;
import com.example.demo.model.User;
import com.example.demo.service.SkillSwapRequestService;
import com.example.demo.dto.SkillSwapRequestDto;
import com.example.demo.service.EmailService;
import org.thymeleaf.context.Context;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.exception.InvalidOperationException;
import com.example.demo.exception.UnauthorizedActionException;
import com.example.demo.repository.UserRepository;

import jakarta.mail.MessagingException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/skillswaprequests")
public class SkillSwapRequestController {

    @Autowired
    private SkillSwapRequestService skillSwapRequestService;

    @Autowired
    private EmailService emailService;

    @Autowired
    private UserRepository userRepository;

    // Create a new skill swap request
    @PostMapping
    public ResponseEntity<SkillSwapRequest> createRequest(@RequestBody SkillSwapRequestDto requestDto) {
        SkillSwapRequest newRequest = skillSwapRequestService.createSkillSwapRequest(
                requestDto.getRequesterId(),
                requestDto.getResponderId(),
                requestDto.getSkillRequestedId(), // Changed to ID
                requestDto.getSkillOffered()
        );
        return new ResponseEntity<>(newRequest, HttpStatus.CREATED);
    }

    // Get all skill swap requests
    @GetMapping
    public List<SkillSwapRequest> getAllRequests() {
        return skillSwapRequestService.getAllSkillSwapRequests();
    }

    // Get a single skill swap request by ID
    @GetMapping("/{id}")
    public ResponseEntity<SkillSwapRequest> getRequestById(@PathVariable Long id) {
        return skillSwapRequestService.getSkillSwapRequestById(id)
                .map(request -> new ResponseEntity<>(request, HttpStatus.OK))
                .orElseThrow(() -> new ResourceNotFoundException("Skill Swap Request not found with id " + id));
    }

    // Update the status of a skill swap request
    @PutMapping("/{id}/status")
    public ResponseEntity<SkillSwapRequest> updateRequestStatus(@PathVariable Long id, @RequestParam SkillSwapStatus status) {
        SkillSwapRequest updatedRequest = skillSwapRequestService.updateSkillSwapRequestStatus(id, status);
        return new ResponseEntity<>(updatedRequest, HttpStatus.OK);
    }

    // Delete a skill swap request
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteRequest(@PathVariable Long id) {
        skillSwapRequestService.deleteSkillSwapRequest(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // Get requests by requester (assuming you have a way to get User object from ID or context)
    // This would typically be handled by security context or a separate service
    // For simplicity, let's assume we can get the User object
    @GetMapping("/byRequester/{requesterId}")
    public List<SkillSwapRequest> getRequestsByRequester(@PathVariable Long requesterId) {
        // In a real app, you'd fetch the User object from a service
        User requester = new User(); // Placeholder
        requester.setId(requesterId);
        return skillSwapRequestService.getRequestsByRequester(requester);
    }

    // Get requests by responder
    @GetMapping("/byResponder/{responderId}")
    public List<SkillSwapRequest> getRequestsByResponder(@PathVariable Long responderId) {
        // In a real app, you'd fetch the User object from a service
        User responder = new User(); // Placeholder
        responder.setId(responderId);
        return skillSwapRequestService.getRequestsByResponder(responder);
    }

    // Endpoint for teacher to confirm completion
    @PutMapping("/{id}/confirmCompletion/teacher/{teacherId}")
    public ResponseEntity<SkillSwapRequest> confirmTeacherCompletion(@PathVariable Long id, @PathVariable Long teacherId, Principal principal) {
        User authenticatedUser = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found."));

        if (!authenticatedUser.getId().equals(teacherId)) {
            throw new UnauthorizedActionException("You are not authorized to confirm completion for this teacher.");
        }

        try {
            SkillSwapRequest updatedRequest = skillSwapRequestService.confirmTeacherCompletion(id, teacherId);

            // Send confirmation email to student
            Context context = new Context();
            context.setVariable("studentName", updatedRequest.getRequester().getName());
            context.setVariable("courseTitle", updatedRequest.getSkillRequested().getName()); // Get name from Skill object
            context.setVariable("teacherName", updatedRequest.getResponder().getName());
            context.setVariable("teacherEmail", updatedRequest.getResponder().getEmail());
            emailService.sendEmail(updatedRequest.getRequester().getEmail(), "Skill Learning Request Accepted!", "skill-confirmation-email", context);

            return new ResponseEntity<>(updatedRequest, HttpStatus.OK);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send confirmation email: " + e.getMessage(), e);
        }
    }

    // Endpoint for learner to confirm completion
    @PutMapping("/{id}/confirmCompletion/learner/{learnerId}")
    public ResponseEntity<SkillSwapRequest> confirmLearnerCompletion(@PathVariable Long id, @PathVariable Long learnerId, Principal principal) {
        User authenticatedUser = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found."));

        if (!authenticatedUser.getId().equals(learnerId)) {
            throw new UnauthorizedActionException("You are not authorized to confirm completion for this learner.");
        }

        SkillSwapRequest updatedRequest = skillSwapRequestService.confirmLearnerCompletion(id, learnerId);
        return new ResponseEntity<>(updatedRequest, HttpStatus.OK);
    }

    // Endpoint for refunding a skill swap request
    @PutMapping("/{id}/refund")
    public ResponseEntity<Void> refundRequest(@PathVariable Long id) {
        skillSwapRequestService.refundSkillSwapRequest(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}