package com.rituraj.freshsenseai.utils;

import java.util.regex.Pattern;

public class ValidationUtils {

    // Email validation pattern
    private static final String EMAIL_PATTERN =
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

    private static final Pattern pattern = Pattern.compile(EMAIL_PATTERN);

    public static boolean isValidEmail(String email) {
        if (email == null) return false;
        return pattern.matcher(email).matches();
    }

    public static boolean isValidPassword(String password) {
        if (password == null) return false;
        return password.length() >= 6;
    }

    public static boolean isValidName(String name) {
        if (name == null) return false;
        return name.length() >= 2 && name.matches("[A-Za-z\\s]+");
    }
}
