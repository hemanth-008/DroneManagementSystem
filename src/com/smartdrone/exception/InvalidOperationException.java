package com.smartdrone.exception;

public class InvalidOperationException extends DeliveryException {
    private static final long serialVersionUID = 1L;
    public InvalidOperationException(String message) { super(message); }
}
