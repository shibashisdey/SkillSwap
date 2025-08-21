package com.example.demo.controller;

import com.example.demo.model.User;
import com.example.demo.model.Role;
import com.example.demo.model.RefreshToken;
import com.example.demo.model.BlacklistedToken;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.RefreshTokenRepository;
import com.example.demo.repository.BlacklistedTokenRepository;
import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.exception.InvalidOperationException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.service.JwtService;
import com.example.demo.service.EmailService;
import com.example.demo.dto.UserRegistrationDto;

import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.thymeleaf.context.Context;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private BlacklistedTokenRepository blacklistedTokenRepository;

    @Autowired
    private UserDetailsService userDetailsService; // Injected UserDetailsService

    // DTO for authentication response
    static class AuthResponseDto {
        public String accessToken;
        public String refreshToken;
    }

    // DTO for login request
    static class LoginRequestDto {
        public String email;
        public String password;
    }

    // DTO for refresh token request
    static class RefreshTokenRequestDto {
        public String refreshToken;
    }

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody UserRegistrationDto registrationDto) {
        if (userRepository.findByEmail(registrationDto.getEmail()).isPresent()) {
            throw new DuplicateResourceException("Email is already taken!");
        }

        User user = new User();
        user.setName(registrationDto.getName());
        user.setEmail(registrationDto.getEmail());
        user.setPassword(passwordEncoder.encode(registrationDto.getPassword()));
        user.setBio(registrationDto.getBio());
        user.setProfilePhotoUrl(registrationDto.getProfilePhotoUrl());
        user.setGender(registrationDto.getGender());
        user.setPhoneNumber(registrationDto.getPhoneNumber());

        user.setEnabled(false); // User is disabled until email verification
        user.setVerificationToken(UUID.randomUUID().toString()); // Generate verification token
        user.setVerificationTokenExpiryDate(Instant.now().plusSeconds(86400)); // 24 hours
        // Assign default role (e.g., USER)
        user.getRoles().add(Role.USER);

        userRepository.save(user);

        try {
            String verificationLink = "http://localhost:8080/api/auth/verify?token=" + user.getVerificationToken();
            Context context = new Context();
            context.setVariable("userName", user.getName());
            context.setVariable("verificationLink", verificationLink);
            emailService.sendEmail(user.getEmail(), "Email Verification for Skill Swap Platform", "verification-email", context);
        } catch (MessagingException e) {
            // Log the error, but don't prevent user registration
            logger.error("Failed to send verification email: {}", e.getMessage(), e);
        }

        return new ResponseEntity<>("User registered successfully! Please check your email for verification.", HttpStatus.OK);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> authenticateUser(@RequestBody LoginRequestDto loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.email, loginRequest.password));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        var userDetails = (org.springframework.security.core.userdetails.User) authentication.getPrincipal();
        var user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String accessToken = jwtService.generateToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        // Save refresh token
        RefreshToken refreshTokenEntity = refreshTokenRepository.findByUser(user)
                .orElse(new RefreshToken());
        refreshTokenEntity.setUser(user);
        refreshTokenEntity.setToken(refreshToken);
        refreshTokenEntity.setExpiryDate(Instant.now().plusMillis(jwtService.getRefreshExpiration()));
        refreshTokenRepository.save(refreshTokenEntity);

        AuthResponseDto response = new AuthResponseDto();
        response.accessToken = accessToken;
        response.refreshToken = refreshToken;

        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<AuthResponseDto> refreshToken(@RequestBody RefreshTokenRequestDto request) {
        String requestRefreshToken = request.refreshToken;
        return refreshTokenRepository.findByToken(requestRefreshToken)
                .map(oldRefreshToken -> {
                    if (oldRefreshToken.getExpiryDate().isBefore(Instant.now())) {
                        throw new ResourceNotFoundException("Refresh token has expired. Please log in again.");
                    }
                    // Load UserDetails from CustomUserDetailsService
                    UserDetails userDetails = userDetailsService.loadUserByUsername(oldRefreshToken.getUser().getEmail());

                    // Invalidate old refresh token
                    refreshTokenRepository.delete(oldRefreshToken);

                    // Generate new access and refresh tokens
                    String newAccessToken = jwtService.generateToken(userDetails);
                    String newRefreshToken = jwtService.generateRefreshToken(userDetails);

                    // Save new refresh token
                    RefreshToken newRefreshTokenEntity = new RefreshToken();
                    newRefreshTokenEntity.setUser(oldRefreshToken.getUser());
                    newRefreshTokenEntity.setToken(newRefreshToken);
                    newRefreshTokenEntity.setExpiryDate(Instant.now().plusMillis(jwtService.getRefreshExpiration()));
                    refreshTokenRepository.save(newRefreshTokenEntity);

                    AuthResponseDto response = new AuthResponseDto();
                    response.accessToken = newAccessToken;
                    response.refreshToken = newRefreshToken;
                    return ResponseEntity.ok(response);
                })
                .orElseThrow(() -> new ResourceNotFoundException("Refresh token is not in database!"));
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpServletRequest request) {
        final String authHeader = request.getHeader("Authorization");
        final String jwt;

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return new ResponseEntity<>("No JWT token found in request headers.", HttpStatus.BAD_REQUEST);
        }

        jwt = authHeader.substring(7);

        // Blacklist the access token
        BlacklistedToken blacklistedToken = new BlacklistedToken();
        blacklistedToken.setToken(jwt);
        blacklistedToken.setExpiryDate(jwtService.extractExpiration(jwt).toInstant());
        blacklistedTokenRepository.save(blacklistedToken);

        // Delete the refresh token associated with the user
        String userEmail = jwtService.extractUsername(jwt);
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found for logout."));
        refreshTokenRepository.deleteByUser(user);

        return new ResponseEntity<>("Logged out successfully.", HttpStatus.OK);
    }

    @GetMapping("/verify")
    public ResponseEntity<String> verifyUser(@RequestParam("token") String token) {
        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid verification token."));

        if (user.getVerificationTokenExpiryDate().isBefore(Instant.now())) {
            throw new InvalidOperationException("Verification token has expired. Please register again.");
        }

        user.setEnabled(true);
        user.setCredits(1000);
        user.setVerificationToken(null); // Clear the token after verification
        user.setVerificationTokenExpiryDate(null); // Clear expiry date
        userRepository.save(user);
        return new ResponseEntity<>("Email verified successfully! You can now log in.", HttpStatus.OK);
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<String> resendVerificationEmail(@RequestParam("email") String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));

        if (user.isEnabled()) {
            return new ResponseEntity<>("User is already enabled. No need to resend verification email.", HttpStatus.BAD_REQUEST);
        }

        // Generate new token and expiry
        user.setVerificationToken(UUID.randomUUID().toString());
        user.setVerificationTokenExpiryDate(Instant.now().plusSeconds(86400)); // 24 hours
        userRepository.save(user);

        try {
            String verificationLink = "http://localhost:8080/api/auth/verify?token=" + user.getVerificationToken();
            Context context = new Context();
            context.setVariable("userName", user.getName());
            context.setVariable("verificationLink", verificationLink);
            emailService.sendEmail(user.getEmail(), "Email Verification for Skill Swap Platform", "verification-email", context);
        } catch (MessagingException e) {
            logger.error("Failed to send verification email: {}", e.getMessage(), e);
        }

        return new ResponseEntity<>("Verification email resent successfully! Please check your email.", HttpStatus.OK);
    }
}
