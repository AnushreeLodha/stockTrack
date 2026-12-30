package com.stockTrack.backend.exception;

// insufficient stock error

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String message) {
        super(message);
    }
}
