package com.example.demo.repository;

import com.example.demo.model.SkillSwapRequest;
import com.example.demo.model.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SkillSwapRequestRepository extends JpaRepository<SkillSwapRequest, Long> {
    List<SkillSwapRequest> findByRequester(User requester);
    List<SkillSwapRequest> findByResponder(User responder);
}
