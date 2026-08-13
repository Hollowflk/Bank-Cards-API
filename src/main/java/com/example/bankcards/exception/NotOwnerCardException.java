package com.example.bankcards.exception;

public class NotOwnerCardException extends RuntimeException {
    public NotOwnerCardException(String message) {
        super(message);
    }
}
