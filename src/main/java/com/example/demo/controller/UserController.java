package com.example.demo.controller;

import com.example.demo.exception.*;
import com.example.demo.model.User;
import com.example.demo.model.Skill;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.SkillRepository;
import com.example.demo.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.security.Principal;

import java.util.List;
import java.util.Optional;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private FileStorageService fileStorageService;

    // Create a new user
    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        // In a real application, you would hash the password before saving
        User savedUser = userRepository.save(user);
        return new ResponseEntity<>(savedUser, HttpStatus.CREATED);
    }

    // Get all users
    @GetMapping
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Get user by ID
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(user -> new ResponseEntity<>(user, HttpStatus.OK))
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));
    }

    // Update user profile (excluding skills for now, will be separate endpoint)
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User userDetails, Principal principal) {
        User authenticatedUser = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found."));

        if (!authenticatedUser.getId().equals(id)) {
            throw new UnauthorizedActionException("You are not authorized to update this user's profile.");
        }

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));

        user.setName(userDetails.getName());
        user.setEmail(userDetails.getEmail());
        user.setBio(userDetails.getBio());
        user.setProfilePhotoUrl(userDetails.getProfilePhotoUrl());
        user.setGender(userDetails.getGender());
        user.setPhoneNumber(userDetails.getPhoneNumber());
        // Do not update password directly here without proper security measures
        User updatedUser = userRepository.save(user);
        return new ResponseEntity<>(updatedUser, HttpStatus.OK);
    }

    // Delete a user
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteUser(@PathVariable Long id) {
        userRepository.deleteById(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // Endpoint to add skills to a user (offered or desired)
    @PostMapping("/{userId}/skills/{type}") // type can be 'offered' or 'desired'
    public ResponseEntity<User> addSkillToUser(@PathVariable Long userId, @PathVariable String type, @RequestBody Skill skill, Principal principal) {
        User authenticatedUser = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found."));

        if (!authenticatedUser.getId().equals(userId)) {
            throw new UnauthorizedActionException("You are not authorized to add skills to this user's profile.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + userId));

        // Find or create the skill
        // Find or create the skill
        Optional<Skill> existingSkillOptional = skillRepository.findByName(skill.getName());
        Skill existingSkill;
        if (existingSkillOptional.isPresent()) {
            existingSkill = existingSkillOptional.get();
            // If the skill already exists and is offered by this user, it's a duplicate operation
            if (user.getSkillsOffered().contains(existingSkill)) {
                throw new DuplicateResourceException("Skill '" + skill.getName() + "' is already offered by this user.");
            }
        } else {
            // Create a new skill entry, initially unverified
            existingSkill = new Skill(skill.getName(), skill.getCreditCost());
            existingSkill.setVerifiedByAdmin(false); // Must be verified by admin
            existingSkill.setSubmittedBy(user); // Set the user who submitted the skill
            existingSkill = skillRepository.save(existingSkill);
        }

        if ("offered".equalsIgnoreCase(type)) {
            user.getSkillsOffered().add(existingSkill);
        } else if ("desired".equalsIgnoreCase(type)) {
            user.getSkillsDesired().add(existingSkill);
        } else {
            throw new InvalidOperationException("Invalid skill type: " + type + ". Must be 'offered' or 'desired'.");
        }
        User updatedUser = userRepository.save(user);
        return new ResponseEntity<>(updatedUser, HttpStatus.OK);
    }

    // Endpoint to remove skills from a user
    @DeleteMapping("/{userId}/skills/{type}/{skillName}")
    public ResponseEntity<User> removeSkillFromUser(@PathVariable Long userId, @PathVariable String type, @PathVariable String skillName, Principal principal) {
        User authenticatedUser = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found."));

        if (!authenticatedUser.getId().equals(userId)) {
            throw new UnauthorizedActionException("You are not authorized to remove skills from this user's profile.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + userId));

        Skill skillToRemove = skillRepository.findByName(skillName)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found with name " + skillName));

        boolean removed = false;
        if ("offered".equalsIgnoreCase(type)) {
            removed = user.getSkillsOffered().remove(skillToRemove);
        } else if ("desired".equalsIgnoreCase(type)) {
            removed = user.getSkillsDesired().remove(skillToRemove);
        } else {
            throw new InvalidOperationException("Invalid skill type: " + type + ". Must be 'offered' or 'desired'.");
        }

        if (!removed) {
            throw new ResourceNotFoundException("Skill '" + skillName + "' not found on user's " + type + " list.");
        }
        User updatedUser = userRepository.save(user);
        return new ResponseEntity<>(updatedUser, HttpStatus.OK);
    }

    // Endpoint for user to submit a skill for admin verification
    @PostMapping("/{userId}/skills/submit")
    public ResponseEntity<User> submitSkillForVerification(@PathVariable Long userId, @RequestBody Skill skill, Principal principal) {
        User authenticatedUser = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found."));

        if (!authenticatedUser.getId().equals(userId)) {
            throw new UnauthorizedActionException("You are not authorized to submit skills for this user.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + userId));

        // Create a new skill entry, initially unverified
        Skill newSkill = new Skill(skill.getName(), skill.getCreditCost());
        newSkill.setVerifiedByAdmin(false); // Must be verified by admin
        newSkill.setSubmittedBy(user); // Set the user who submitted the skill
        Skill savedSkill = skillRepository.save(newSkill);

        // Add the skill to the user's offered skills
        user.getSkillsOffered().add(savedSkill);
        User updatedUser = userRepository.save(user);

        return new ResponseEntity<>(updatedUser, HttpStatus.CREATED);
    }

    // Endpoint for user to set credit cost for their own offered skill
    @PutMapping("/{userId}/skills/{skillId}/creditCost")
    public ResponseEntity<Skill> setSkillCreditCost(@PathVariable Long userId, @PathVariable Long skillId, @RequestParam int creditCost, Principal principal) {
        User authenticatedUser = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found."));

        if (!authenticatedUser.getId().equals(userId)) {
            throw new UnauthorizedActionException("You are not authorized to set credit cost for this user's skills.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + userId));

        Skill skillToUpdate = skillRepository.findById(skillId)
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found with id " + skillId));

        // Verify that the skill belongs to the user's offered skills
        if (!user.getSkillsOffered().contains(skillToUpdate)) {
            throw new SkillNotOfferedException("User does not offer this skill.");
        }

        skillToUpdate.setCreditCost(creditCost);
        Skill updatedSkill = skillRepository.save(skillToUpdate);

        return new ResponseEntity<>(updatedSkill, HttpStatus.OK);
    }

    // Endpoint for user to upload a profile photo
    @PostMapping("/{userId}/profilePhoto")
    public ResponseEntity<User> uploadProfilePhoto(@PathVariable Long userId, @RequestParam("file") MultipartFile file, Principal principal) {
        User authenticatedUser = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found."));

        if (!authenticatedUser.getId().equals(userId)) {
            throw new UnauthorizedActionException("You are not authorized to upload a photo for this user.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + userId));

        String fileName = fileStorageService.storeFile(file, userId);

        String fileDownloadUri = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/images/")
                .path(fileName)
                .toUriString();

        user.setProfilePhotoUrl(fileDownloadUri);
        User updatedUser = userRepository.save(user);

        return new ResponseEntity<>(updatedUser, HttpStatus.OK);
    }
}
