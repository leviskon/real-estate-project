package com.real_estate.main.utils;

public class KyrgyzPhoneValidator {
    private static boolean isValidKyrgyzPhoneNumber(String phoneNumber) {
        String regex = "^\\+996\\d{9}$";
        return phoneNumber.matches(regex);
    }

    public static void checkPhoneNumber(String phoneNumber) {
        if (!isValidKyrgyzPhoneNumber(phoneNumber)) {
            throw new IllegalArgumentException("Неправильный номер телефона!");
        }
    }
}
