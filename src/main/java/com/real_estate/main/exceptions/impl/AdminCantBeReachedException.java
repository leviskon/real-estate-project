package com.real_estate.main.exceptions.impl;

public class AdminCantBeReachedException extends ResourceNotFoundException{
    public AdminCantBeReachedException(String message) {
        super(message);
    }
}
