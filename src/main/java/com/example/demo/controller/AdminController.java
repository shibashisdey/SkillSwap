package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.model.Skill;
import com.example.demo.service.AdminService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')") // Only users with ADMIN role can access these endpoints
public class AdminController {

    @Autowired
    private AdminService adminService;

    // Admin: Get all users
    @GetMapping("/users")
    public List<User> getAllUsers() {
        return adminService.getAllUsers();
    }

    // Admin: Suspend/Enable a user
    @PutMapping("/users/{id}/status")
    public ResponseEntity<User> updateUserStatus(@PathVariable Long id, @RequestParam boolean enabled) {
        User updatedUser = adminService.updateUserStatus(id, enabled);
        return new ResponseEntity<>(updatedUser, HttpStatus.OK);
    }

    // Admin: Delete a user
    @DeleteMapping("/users/{id}")
    public ResponseEntity<HttpStatus> deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // Admin: Get all skills (including unverified)
    @GetMapping("/skills")
    public List<Skill> getAllSkills() {
        return adminService.getAllSkills();
    }

    // Admin: Verify a skill
    @PutMapping("/skills/{id}/verify")
    public ResponseEntity<Skill> verifySkill(@PathVariable Long id, @RequestParam boolean verified) {
        Skill updatedSkill = adminService.verifySkill(id, verified);
        return new ResponseEntity<>(updatedSkill, HttpStatus.OK);
    }

    // Admin: Set credit cost for a skill
    @PutMapping("/skills/{id}/creditCost")
    public ResponseEntity<Skill> setSkillCreditCost(@PathVariable Long id, @RequestParam int creditCost) {
        Skill updatedSkill = adminService.setSkillCreditCost(id, creditCost);
        return new ResponseEntity<>(updatedSkill, HttpStatus.OK);
    }
}