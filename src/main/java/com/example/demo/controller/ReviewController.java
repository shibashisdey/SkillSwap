package com.example.demo.controller;

import com.example.demo.model.Review;
import com.example.demo.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import com.example.demo.exception.ResourceNotFoundException;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    // DTO for submitting a review
    static class ReviewSubmissionDto {
        public Long reviewerId;
        public Long reviewedUserId;
        public Long reviewedSkillId;
        public int rating;
        public String comment;
    }

    @PostMapping
    public ResponseEntity<Review> submitReview(@RequestBody ReviewSubmissionDto reviewDto) {
        Review newReview = reviewService.submitReview(
                reviewDto.reviewerId,
                reviewDto.reviewedUserId,
                reviewDto.reviewedSkillId,
                reviewDto.rating,
                reviewDto.comment
        );
        return new ResponseEntity<>(newReview, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Review> getReviewById(@PathVariable Long id) {
        return reviewService.getReviewById(id)
                .map(review -> new ResponseEntity<>(review, HttpStatus.OK))
                .orElseThrow(() -> new ResourceNotFoundException("Review not found with id " + id));
    }

    @GetMapping("/user/{reviewedUserId}")
    public List<Review> getReviewsByReviewedUser(@PathVariable Long reviewedUserId) {
        return reviewService.getReviewsByReviewedUser(reviewedUserId);
    }

    @GetMapping("/skill/{reviewedSkillId}")
    public List<Review> getReviewsByReviewedSkill(@PathVariable Long reviewedSkillId) {
        return reviewService.getReviewsByReviewedSkill(reviewedSkillId);
    }

    @GetMapping("/reviewer/{reviewerId}")
    public List<Review> getReviewsByReviewer(@PathVariable Long reviewerId) {
        return reviewService.getReviewsByReviewer(reviewerId);
    }
}
