package com.example.demo.controller;

import com.example.demo.exception.*;
import com.example.demo.model.Skill;
import com.example.demo.model.User;
import com.example.demo.model.SkillSwapRequest;
import com.example.demo.model.SkillSwapStatus;
import com.example.demo.repository.SkillRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.SkillSwapRequestService;
import com.example.demo.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.thymeleaf.context.Context;

import jakarta.mail.MessagingException;

import java.util.Optional;
import java.security.Principal;

@RestController
@RequestMapping("/api/learn")
public class LearningController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private SkillSwapRequestService skillSwapRequestService;

    @Autowired
    private EmailService emailService;

    // Endpoint to initiate a learning session (buy a skill)
    @PostMapping("/{learnerId}/skill/{skillId}")
    public ResponseEntity<String> learnSkill(@PathVariable Long learnerId, @PathVariable Long skillId, Principal principal) {
        User authenticatedUser = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found."));

        if (!authenticatedUser.getId().equals(learnerId)) {
            throw new UnauthorizedActionException("You are not authorized to initiate learning for this user.");
        }

        User learner = userRepository.findById(learnerId)
                .orElseThrow(() -> new ResourceNotFoundException("Learner not found with id " + learnerId));

        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found with id " + skillId));

        // Ensure the skill is verified and has a cost
        if (!skill.isVerifiedByAdmin()) {
            throw new SkillNotVerifiedException("Skill is not yet verified by admin.");
        }
        if (skill.getCreditCost() <= 0) {
            throw new InvalidOperationException("Skill has no credit cost defined.");
        }

        // Find the teacher (owner of the skill)
        User teacher = skill.getSubmittedBy();

        // Check if learner has enough credits to initiate the request
        if (learner.getCredits() < skill.getCreditCost()) {
            throw new InsufficientCreditsException("Insufficient credits to initiate learning request.");
        }

        // Create a SkillSwapRequest to track this learning session
        try {
            SkillSwapRequest newRequest = skillSwapRequestService.createSkillSwapRequest(
                    learner.getId(),
                    teacher.getId(),
                    skill.getId(), // Skill requested by ID
                    null // No skill offered in return for this type of transaction
            );

            // Send email to teacher
            Context context = new Context();
            context.setVariable("teacherName", teacher.getName());
            context.setVariable("studentName", learner.getName());
            context.setVariable("courseTitle", skill.getName());
            context.setVariable("offeredCredits", skill.getCreditCost());
            emailService.sendEmail(teacher.getEmail(), "New Skill Learning Request", "skill-request-email", context);

            return new ResponseEntity<>("Learning request initiated. Waiting for teacher confirmation. Email sent to teacher.", HttpStatus.OK);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send skill request email: " + e.getMessage(), e);
        }
    }
}