package com.example.bankapp.common.util;

public final class InputSanitizer {

    private InputSanitizer() {
    }

    public static String sanitizeFreeText(String value) {
        if (value == null) {
            return null;
        }

        StringBuilder sanitized = new StringBuilder(value.length());
        for (char ch : value.trim().toCharArray()) {
            if (Character.isISOControl(ch) && ch != '\n' && ch != '\r' && ch != '\t') {
                continue;
            }
            if (ch == '<' || ch == '>' || ch == '"' || ch == '\'') {
                continue;
            }
            sanitized.append(ch);
        }
        return sanitized.toString();
    }

    public static String escapeSqlLikePattern(String value) {
        if (value == null) {
            return null;
        }

        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
