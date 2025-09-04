package com.jeffersonandrade.exception;

public class CardFinishedException extends RuntimeException {
    public CardFinishedException(String message) {
        super(message);
    }

    public CardFinishedException(String message, Throwable cause) {
        super(message, cause);
    }

}
