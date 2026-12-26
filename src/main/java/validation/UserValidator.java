package validation;

import java.util.Locale;

public final class UserValidator {
    private static final int MAX_NAME_LENGTH = 120;
    private static final int MIN_AGE = 0;
    private static final int MAX_AGE = 150;

    private UserValidator() {
    }

    public static String normalizeName (String name) {
        return name == null ? "" : name.trim();
    }

    public static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    public static void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя не должно быть пустым");
        }
        if (normalizeName(name).length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Имя не должно превышать " + MAX_NAME_LENGTH + " символов");
        }
    }

    public static void validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email не должен быть пустым");
        }
        String normalized = normalizeEmail(email);
        if (!normalized.contains("@")) {
            throw new IllegalArgumentException("Некорректный email");
        }
    }

    public static void validateAge(Integer age) {
        if (age == null) {
            throw new IllegalArgumentException("Возраст не должен быть пустым");
        }
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new IllegalArgumentException("Возраст должен быть в диапазоне " + MIN_AGE + ".." + MAX_AGE);
        }
    }
    public static void validateId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("id должен быть положительным числом");
        }
    }

    public static void validateUserInput(String name, String email, Integer age) {
        validateName(name);
        validateEmail(email);
        validateAge(age);
    }
}
