package net.urumbu.phys_lab_ms.service;

import org.springframework.stereotype.Service;

@Service
public class PasswordValidator {

    private static final int MIN_LENGTH = 10;
    private static final int MAX_LENGTH = 128;

    /**
     * Validates password against security constraints
     * @param password the password to validate
     * @return null if valid, otherwise returns error message
     */
    public String validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            return "Password is required";
        }

        if (password.length() < MIN_LENGTH) {
            return "Password must be at least " + MIN_LENGTH + " characters long";
        }

        if (password.length() > MAX_LENGTH) {
            return "Password must not exceed " + MAX_LENGTH + " characters";
        }

        if (!containsUppercase(password)) {
            return "Password must contain at least one uppercase letter (A-Z)";
        }

        if (!containsLowercase(password)) {
            return "Password must contain at least one lowercase letter (a-z)";
        }

        if (!containsDigit(password)) {
            return "Password must contain at least one digit (0-9)";
        }

        if (!containsSpecialCharacter(password)) {
            return "Password must contain at least one special character (!@#$%^&*()_+-=[]{}|;:,.<>?)";
        }

        // Check for common weak patterns
        if (containsSequentialChars(password)) {
            return "Password contains too many sequential characters (abc, 123, etc.)";
        }

        return null; // Password is valid
    }

    /**
     * Validates password against constraints AND checks if it's different from username
     */
    public String validatePasswordWithUsername(String password, String username) {
        String basicValidation = validatePassword(password);
        if (basicValidation != null) {
            return basicValidation;
        }

        if (password.toLowerCase().contains(username.toLowerCase())) {
            return "Password cannot contain your username";
        }

        return null; // Password is valid
    }

    private boolean containsUppercase(String password) {
        return password.matches(".*[A-Z].*");
    }

    private boolean containsLowercase(String password) {
        return password.matches(".*[a-z].*");
    }

    private boolean containsDigit(String password) {
        return password.matches(".*[0-9].*");
    }

    private boolean containsSpecialCharacter(String password) {
        return password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{}|;:,.<>?].*");
    }

    private boolean containsSequentialChars(String password) {
        // Check for 3+ sequential characters (abc, 123, etc.)
        for (int i = 0; i < password.length() - 2; i++) {
            char c1 = password.charAt(i);
            char c2 = password.charAt(i + 1);
            char c3 = password.charAt(i + 2);

            if ((c1 + 1 == c2 && c2 + 1 == c3) || (c1 - 1 == c2 && c2 - 1 == c3)) {
                return true;
            }
        }
        return false;
    }
}
