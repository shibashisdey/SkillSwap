package com.example.demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class SkillNotVerifiedException extends RuntimeException {

    public SkillNotVerifiedException(String message) {
        super(message);
    }

    public SkillNotVerifiedException(String message, Throwable cause) {
        super(message, cause);
    }
}
