package com.freelance.util;

import com.freelance.exception.InvalidInputException;

public class InputValidator {

    public static String requireNonEmpty(String value, String fieldName) throws InvalidInputException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    public static String validateEmail(String email) throws InvalidInputException {
        String clean = requireNonEmpty(email, "Email");
        if (!clean.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new InvalidInputException("Invalid email format: " + clean);
        }
        return clean;
    }

    public static String validatePhone(String phone) throws InvalidInputException {
        String clean = requireNonEmpty(phone, "Phone");
        if (!clean.matches("^[0-9+\\-\\s()]{7,20}$")) {
            throw new InvalidInputException("Phone number must be 7-20 valid digits/symbols.");
        }
        return clean;
    }

    public static double parsePositiveDouble(String text, String fieldName) throws InvalidInputException {
        String clean = requireNonEmpty(text, fieldName);
        try {
            double val = Double.parseDouble(clean);
            if (val <= 0) {
                throw new InvalidInputException(fieldName + " must be greater than 0.");
            }
            return val;
        } catch (NumberFormatException e) {
            throw new InvalidInputException(fieldName + " must be a valid number.");
        }
    }

    public static double parseNonNegativeDouble(String text, String fieldName) throws InvalidInputException {
        String clean = requireNonEmpty(text, fieldName);
        try {
            double val = Double.parseDouble(clean);
            if (val < 0) {
                throw new InvalidInputException(fieldName + " cannot be negative.");
            }
            return val;
        } catch (NumberFormatException e) {
            throw new InvalidInputException(fieldName + " must be a valid number.");
        }
    }

    public static int parsePositiveInt(String text, String fieldName) throws InvalidInputException {
        String clean = requireNonEmpty(text, fieldName);
        try {
            int val = Integer.parseInt(clean);
            if (val <= 0) {
                throw new InvalidInputException(fieldName + " must be a positive whole number.");
            }
            return val;
        } catch (NumberFormatException e) {
            throw new InvalidInputException(fieldName + " must be a valid integer.");
        }
    }

    public static int parseNonNegativeInt(String text, String fieldName) throws InvalidInputException {
        String clean = requireNonEmpty(text, fieldName);
        try {
            int val = Integer.parseInt(clean);
            if (val < 0) {
                throw new InvalidInputException(fieldName + " cannot be negative.");
            }
            return val;
        } catch (NumberFormatException e) {
            throw new InvalidInputException(fieldName + " must be a valid integer.");
        }
    }
}
