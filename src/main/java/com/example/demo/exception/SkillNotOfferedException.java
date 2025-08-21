package com.example.demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class SkillNotOfferedException extends RuntimeException {

    public SkillNotOfferedException(String message) {
        super(message);
    }

    public SkillNotOfferedException(String message, Throwable cause) {
        super(message, cause);
    }
}
