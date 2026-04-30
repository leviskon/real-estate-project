package com.real_estate.main.utils;

public class PasswordValidator {

    private static boolean isValidPassword(String password){
        if (password.length() <= 8) {
            throw new IllegalArgumentException("Длина пароля должна быть не меньше 8 символов.");
        }
        boolean hasUppercase = false;
        boolean hasLowercase = false;
        boolean hasSpecialChars = false;
        boolean hasDigits = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                hasUppercase = true;
            } else if (Character.isLowerCase(c)) {
                hasLowercase = true;
            } else if (isSpecialChar(c)) {
                hasSpecialChars = true;
            } else if (Character.isDigit(c)) {
                hasDigits = true;
            }
        }
        return hasUppercase && hasLowercase && hasSpecialChars && hasDigits;
    }
    private static boolean isSpecialChar(char c) {
        String specialChars = "<([{^-=$!|]})?*+.>";
        return specialChars.contains(String.valueOf(c));
    }

    public static void checkPassword(String password){
        if(!isValidPassword(password)){
            throw new IllegalArgumentException("Пароль должен содержать буквы Верхнего регистра, " +
                    "Нижнего регистра, " +
                    "Специальных символов и " +
                    "Чисел.");
        }
    }
}
