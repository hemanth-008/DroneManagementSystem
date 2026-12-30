package com.smartdrone.exception;

public class OutOfRangeException extends DeliveryException {
    private static final long serialVersionUID = 1L;
    public OutOfRangeException(String message) { super(message); }
}
