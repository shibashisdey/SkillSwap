package com.example.demo.repository;

import com.example.demo.model.Review;
import com.example.demo.model.User;
import com.example.demo.model.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByReviewedUser(User reviewedUser);
    List<Review> findByReviewedSkill(Skill reviewedSkill);
    List<Review> findByReviewer(User reviewer);
    Optional<Review> findByReviewerAndReviewedUserAndReviewedSkill(User reviewer, User reviewedUser, Skill reviewedSkill);
}
