package com.smartdrone.exception;

public class DuplicateUserException extends DeliveryException {
    private static final long serialVersionUID = 1L;
    public DuplicateUserException(String message) { super(message); }
}
