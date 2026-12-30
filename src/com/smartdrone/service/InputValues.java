package com.smartdrone.service;

import com.smartdrone.exception.InvalidInputException;

public class InputValues {
    public static double positiveNumber(String text, String label) throws InvalidInputException {
        if (text == null || text.trim().isEmpty()) {
            throw new InvalidInputException(label + " is required.");
        }
        try {
            double value = Double.parseDouble(text.trim());
            if (!Double.isFinite(value) || value <= 0) {
                throw new InvalidInputException(label + " must be above zero.");
            }
            return value;
        } catch (NumberFormatException error) {
            throw new InvalidInputException(label + " must be a number.");
        }
    }
}
