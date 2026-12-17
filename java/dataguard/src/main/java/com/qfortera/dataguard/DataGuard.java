package com.qfortera.dataguard;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.TreeMap;

/** Default-deny projection of a flat, stable string map; not a general-purpose DLP scanner. */
public final class DataGuard {
    private final Map<String, FieldRule> rules;

    public DataGuard(Map<String, FieldRule> rules) {
        if (rules == null || rules.isEmpty() || rules.size() > 32)
            throw new IllegalArgumentException("Invalid policy");
        var copy = new HashMap<String, FieldRule>();
        for (var entry : rules.entrySet()) {
            if (!validKey(entry.getKey()) || entry.getValue() == null || copy.size() >= 32
                    || copy.putIfAbsent(entry.getKey(), entry.getValue()) != null)
                throw new IllegalArgumentException("Invalid policy");
        }
        if (copy.isEmpty()) throw new IllegalArgumentException("Invalid policy");
        this.rules = Map.copyOf(copy);
    }

    /** Unknown and invalid fields disappear; oversized or ambiguous inputs throw without a partial result. */
    public Map<String, String> project(Map<String, String> input) {
        if (input == null || input.size() > 128) throw new IllegalArgumentException("Invalid input");
        var output = new TreeMap<String, String>();
        var seen = new HashSet<String>();
        int count = 0;
        for (var entry : input.entrySet()) {
            if (++count > 128) throw new IllegalArgumentException("Invalid input");
            String key = entry.getKey();
            if (!validKey(key)) continue;
            FieldRule rule = rules.get(key);
            if (rule == null) continue;
            if (!seen.add(key)) throw new IllegalArgumentException("Ambiguous input");
            String value = entry.getValue();
            if (rule.accepts(value)) output.put(key, value);
        }
        return Collections.unmodifiableMap(output);
    }

    private static boolean validKey(String key) {
        if (key == null || key.isEmpty() || key.length() > 64 || !FieldRule.asciiLetter(key.charAt(0))) return false;
        for (int i = 1; i < key.length(); i++) {
            char c = key.charAt(i);
            if (!(FieldRule.asciiLetter(c) || c >= '0' && c <= '9' || c == '.' || c == '_' || c == '-')) return false;
        }
        return true;
    }
}
