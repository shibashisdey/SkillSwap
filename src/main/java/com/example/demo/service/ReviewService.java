package com.example.demo.service;

import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.model.Review;
import com.example.demo.model.User;
import com.example.demo.model.Skill;
import com.example.demo.repository.ReviewRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.SkillRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.exception.InvalidOperationException;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SkillRepository skillRepository;

    public Review submitReview(Long reviewerId, Long reviewedUserId, Long reviewedSkillId, int rating, String comment) {
        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new ResourceNotFoundException("Reviewer not found with id " + reviewerId));
        User reviewedUser = userRepository.findById(reviewedUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Reviewed user not found with id " + reviewedUserId));
        Skill reviewedSkill = skillRepository.findById(reviewedSkillId)
                .orElseThrow(() -> new ResourceNotFoundException("Reviewed skill not found with id " + reviewedSkillId));

        // Basic validation
        if (rating < 1 || rating > 5) {
            throw new InvalidOperationException("Rating must be between 1 and 5.");
        }

        // Check for duplicate review
        if (reviewRepository.findByReviewerAndReviewedUserAndReviewedSkill(reviewer, reviewedUser, reviewedSkill).isPresent()) {
            throw new DuplicateResourceException("You have already submitted a review for this user and skill.");
        }

        Review review = new Review();
        review.setReviewer(reviewer);
        review.setReviewedUser(reviewedUser);
        review.setReviewedSkill(reviewedSkill);
        review.setRating(rating);
        review.setComment(comment);
        review.setCreatedAt(Timestamp.from(Instant.now()));

        return reviewRepository.save(review);
    }

    public Optional<Review> getReviewById(Long id) {
        return reviewRepository.findById(id);
    }

    public List<Review> getReviewsByReviewedUser(Long reviewedUserId) {
        User reviewedUser = userRepository.findById(reviewedUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Reviewed user not found with id " + reviewedUserId));
        return reviewRepository.findByReviewedUser(reviewedUser);
    }

    public List<Review> getReviewsByReviewedSkill(Long reviewedSkillId) {
        Skill reviewedSkill = skillRepository.findById(reviewedSkillId)
                .orElseThrow(() -> new ResourceNotFoundException("Reviewed skill not found with id " + reviewedSkillId));
        return reviewRepository.findByReviewedSkill(reviewedSkill);
    }

    public List<Review> getReviewsByReviewer(Long reviewerId) {
        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new ResourceNotFoundException("Reviewer not found with id " + reviewerId));
        return reviewRepository.findByReviewer(reviewer);
    }
}
