package com.real_estate.main.exceptions.impl;

public class PasswordNotMatchingException extends ExpectationFailedException {
    public PasswordNotMatchingException(String message) {
        super(message);
    }
}
