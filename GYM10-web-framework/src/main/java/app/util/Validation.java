package app.util;

public final class Validation {
    private Validation() {
    }

    public static boolean isValidEmail(String value) {
        return isLengthInRange(value, 4, 32)
                && value.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    }

    public static boolean isLengthInRange(String value, int min, int max) {
        return value != null && value.length() >= min && value.length() <= max;
    }
}
