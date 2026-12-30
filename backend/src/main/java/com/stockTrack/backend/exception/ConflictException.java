package com.stockTrack.backend.exception;

// 409 conflict error

public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
