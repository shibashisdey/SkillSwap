package com.example.demo.dto;

public class SkillSwapRequestDto {
    private Long requesterId;
    private Long responderId;
    private Long skillRequestedId;
    private String skillOffered;

    // Getters and Setters
    public Long getRequesterId() {
        return requesterId;
    }

    public void setRequesterId(Long requesterId) {
        this.requesterId = requesterId;
    }

    public Long getResponderId() {
        return responderId;
    }

    public void setResponderId(Long responderId) {
        this.responderId = responderId;
    }

    public Long getSkillRequestedId() {
        return skillRequestedId;
    }

    public void setSkillRequestedId(Long skillRequestedId) {
        this.skillRequestedId = skillRequestedId;
    }

    public String getSkillOffered() {
        return skillOffered;
    }

    public void setSkillOffered(String skillOffered) {
        this.skillOffered = skillOffered;
    }
}
