package com.yourapp.taskmanager.validation;

import org.springframework.stereotype.Component;

@Component
public class PasswordValidator {

    private static final int MIN_LENGTH = 6;
    private static final int MAX_LENGTH = 100;

    public boolean isValid(String password) {
        if (password == null || password.isEmpty()) {
            return false;
        }

        if (password.length() < MIN_LENGTH || password.length() > MAX_LENGTH) {
            return false;
        }

        return true;
    }

    public String getPasswordStrength(String password) {
        if (!isValid(password)) {
            return "INVALID";
        }

        int score = 0;

        // Length check
        if (password.length() >= 8) score++;
        if (password.length() >= 12) score++;

        // Contains digit
        if (password.matches(".*\\d.*")) score++;

        // Contains lowercase
        if (password.matches(".*[a-z].*")) score++;

        // Contains uppercase
        if (password.matches(".*[A-Z].*")) score++;

        // Contains special character
        if (password.matches(".*[@#$%^&+=!].*")) score++;

        if (score <= 2) return "WEAK";
        if (score <= 4) return "MEDIUM";
        return "STRONG";
    }

    public boolean hasDigit(String password) {
        return password != null && password.matches(".*\\d.*");
    }

    public boolean hasUpperCase(String password) {
        return password != null && password.matches(".*[A-Z].*");
    }

    public boolean hasLowerCase(String password) {
        return password != null && password.matches(".*[a-z].*");
    }

    public boolean hasSpecialChar(String password) {
        return password != null && password.matches(".*[@#$%^&+=!].*");
    }
}