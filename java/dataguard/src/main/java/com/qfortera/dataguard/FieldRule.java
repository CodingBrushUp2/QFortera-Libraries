package com.qfortera.dataguard;

import java.util.HashSet;
import java.util.Set;

/** An immutable rule. Values are never returned unless they satisfy a trusted rule. */
public final class FieldRule {
    private final Set<String> allowed;
    private final int min, max;

    private FieldRule(Set<String> allowed, int min, int max) {
        this.allowed = allowed;
        this.min = min;
        this.max = max;
    }

    /** Exact, case-sensitive matches against explicitly reviewed ASCII literals. */
    public static FieldRule oneOf(String... values) {
        if (values == null || values.length == 0 || values.length > 32)
            throw new IllegalArgumentException("Invalid literal rule");
        var copy = new HashSet<String>();
        for (String value : values) {
            if (!validLiteral(value) || !copy.add(value))
                throw new IllegalArgumentException("Invalid literal rule");
        }
        return new FieldRule(Set.copyOf(copy), 0, 0);
    }

    /** Canonical unsigned decimal in an inclusive, nonnegative Int32 range. */
    public static FieldRule integer(int min, int max) {
        if (min < 0 || max < min) throw new IllegalArgumentException("Invalid integer rule");
        return new FieldRule(null, min, max);
    }

    private static boolean validLiteral(String value) {
        if (value == null || value.isEmpty() || value.length() > 64) return false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (!(asciiLetter(c) || c >= '0' && c <= '9' || c == '.' || c == '_' || c == '-'))
                return false;
        }
        return true;
    }

    static boolean asciiLetter(char c) {
        return c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z';
    }

    boolean accepts(String value) {
        if (value == null || value.isEmpty() || value.length() > 64) return false;
        if (allowed != null) return allowed.contains(value);
        if (value.length() > 10 || value.length() > 1 && value.charAt(0) == '0') return false;
        long n = 0;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c < '0' || c > '9') return false;
            n = n * 10 + c - '0';
        }
        return n >= min && n <= max;
    }
}
