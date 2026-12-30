package com.smartdrone.exception;

public class InvalidInputException extends DeliveryException {
    private static final long serialVersionUID = 1L;
    public InvalidInputException(String message) { super(message); }
}
