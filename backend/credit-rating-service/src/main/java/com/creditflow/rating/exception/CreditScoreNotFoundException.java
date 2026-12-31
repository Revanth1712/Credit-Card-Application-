package com.creditflow.rating.exception;

public class CreditScoreNotFoundException
        extends RuntimeException {

    public CreditScoreNotFoundException(String message) {
        super(message);
    }
}