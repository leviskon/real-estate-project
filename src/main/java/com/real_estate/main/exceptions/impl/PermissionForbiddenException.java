package com.real_estate.main.exceptions.impl;

import com.real_estate.main.exceptions.BaseException;
import org.springframework.http.HttpStatus;

public class PermissionForbiddenException extends BaseException {
    public PermissionForbiddenException(String message) {
        super(message);
        httpStatus = HttpStatus.FORBIDDEN;
    }
}
