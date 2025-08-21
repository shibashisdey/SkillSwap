package com.example.demo.model;

import com.example.demo.model.Role;
import com.example.demo.model.Skill;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private String password; // Hashed password
    private String bio;
    private String profilePhotoUrl; // Non-mandatory field for profile photo URL
    private String gender; // Non-mandatory field for gender
    private String phoneNumber; // Non-mandatory field for phone number
    private boolean enabled = false; // Default to false, enabled after email verification
    private String verificationToken;
    private Instant verificationTokenExpiryDate; // Expiry date for verification token
    private int credits = 0; // Initialize credits to 0, will be set to 1000 on registration

    @ElementCollection(targetClass = Role.class)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "role")
    @Enumerated(EnumType.STRING)
    private Set<Role> roles = new HashSet<>();

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<Skill> skillsOffered = new HashSet<>();

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<Skill> skillsDesired = new HashSet<>();

    @OneToMany(mappedBy = "reviewer", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Review> reviewsGiven = new HashSet<>();

    @OneToMany(mappedBy = "reviewedUser", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Review> reviewsReceived = new HashSet<>();

    @OneToMany(mappedBy = "payer", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Transaction> transactionsAsPayer = new HashSet<>();

    @OneToMany(mappedBy = "receiver", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Transaction> transactionsAsReceiver = new HashSet<>();

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<CreditPurchase> creditPurchases = new HashSet<>();

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private RefreshToken refreshToken;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getProfilePhotoUrl() {
        return profilePhotoUrl;
    }

    public void setProfilePhotoUrl(String profilePhotoUrl) {
        this.profilePhotoUrl = profilePhotoUrl;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getVerificationToken() {
        return verificationToken;
    }

    public void setVerificationToken(String verificationToken) {
        this.verificationToken = verificationToken;
    }

    public Instant getVerificationTokenExpiryDate() {
        return verificationTokenExpiryDate;
    }

    public void setVerificationTokenExpiryDate(Instant verificationTokenExpiryDate) {
        this.verificationTokenExpiryDate = verificationTokenExpiryDate;
    }

    public int getCredits() {
        return credits;
    }

    public void setCredits(int credits) {
        this.credits = credits;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }

    public Set<Skill> getSkillsOffered() {
        return skillsOffered;
    }

    public void setSkillsOffered(Set<Skill> skillsOffered) {
        this.skillsOffered = skillsOffered;
    }

    public Set<Skill> getSkillsDesired() {
        return skillsDesired;
    }

    public void setSkillsDesired(Set<Skill> skillsDesired) {
        this.skillsDesired = skillsDesired;
    }

    public Set<Review> getReviewsGiven() {
        return reviewsGiven;
    }

    public void setReviewsGiven(Set<Review> reviewsGiven) {
        this.reviewsGiven = reviewsGiven;
    }

    public Set<Review> getReviewsReceived() {
        return reviewsReceived;
    }

    public void setReviewsReceived(Set<Review> reviewsReceived) {
        this.reviewsReceived = reviewsReceived;
    }

    public Set<Transaction> getTransactionsAsPayer() {
        return transactionsAsPayer;
    }

    public void setTransactionsAsPayer(Set<Transaction> transactionsAsPayer) {
        this.transactionsAsPayer = transactionsAsPayer;
    }

    public Set<Transaction> getTransactionsAsReceiver() {
        return transactionsAsReceiver;
    }

    public void setTransactionsAsReceiver(Set<Transaction> transactionsAsReceiver) {
        this.transactionsAsReceiver = transactionsAsReceiver;
    }

    public Set<CreditPurchase> getCreditPurchases() {
        return creditPurchases;
    }

    public void setCreditPurchases(Set<CreditPurchase> creditPurchases) {
        this.creditPurchases = creditPurchases;
    }

    public RefreshToken getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(RefreshToken refreshToken) {
        this.refreshToken = refreshToken;
    }
}
