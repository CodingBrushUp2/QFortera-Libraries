package com.qfortera.dataguard;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public final class ContractSmoke {
    private static void check(boolean condition, String name) {
        if (!condition) throw new AssertionError(name);
    }
    private static Map<String,String> parse(String text) {
        var map = new LinkedHashMap<String,String>();
        if (!text.isEmpty()) for (String pair : text.split(";", -1)) {
            var parts = pair.split("=", 2);
            String key = parts[0].replace("\\n", "\n").replace("\\r", "\r");
            String value = parts[1].equals("~") ? null : parts[1].replace("\\n", "\n").replace("\\r", "\r");
            map.put(key, value);
        }
        return map;
    }
    private static void rejects(Runnable action, String name) {
        try { action.run(); } catch (IllegalArgumentException ex) { return; }
        throw new AssertionError(name);
    }
    public static void main(String[] args) throws Exception {
        var policy = new HashMap<String,FieldRule>();
        policy.put("method", FieldRule.oneOf("GET", "POST"));
        policy.put("status", FieldRule.integer(100, 599));
        policy.put("elapsedMs", FieldRule.integer(0, 600000));
        var guard = new DataGuard(policy);
        policy.clear();
        int count = 0;
        for (var line : Files.readAllLines(Path.of(args[0]))) {
            var parts = line.split("\t", -1);
            var input = parse(parts[1]);
            var before = new LinkedHashMap<>(input);
            var expected = parse(parts[2]);
            var actual = guard.project(input);
            check(actual.equals(expected), parts[0]);
            check(new ArrayList<>(actual.keySet()).equals(new ArrayList<>(expected.keySet())), parts[0]+" order");
            check(input.equals(before), parts[0]+" no mutation");
            count++;
        }
        var caseInsensitive = new TreeMap<String,String>(String.CASE_INSENSITIVE_ORDER);
        caseInsensitive.put("METHOD", "GET");
        check(guard.project(caseInsensitive).isEmpty(), "caller comparator");
        var big = new HashMap<String,String>();
        for (int i = 0; i < 128; i++) big.put("key"+i, "test");
        check(guard.project(big).isEmpty(), "128 input fields");
        big.put("method", "GET");
        rejects(() -> guard.project(big), "input bound");
        rejects(() -> guard.project(null), "null input");
        rejects(() -> FieldRule.oneOf("GET", "GET"), "duplicate policy literal");
        rejects(() -> FieldRule.oneOf("bad\nvalue"), "unsafe policy literal");
        rejects(() -> FieldRule.integer(-1, 1), "negative minimum");
        rejects(() -> FieldRule.integer(2, 1), "inverted range");
        rejects(() -> new DataGuard(Map.of()), "empty policy");
        rejects(() -> new DataGuard(Map.of("bad key", FieldRule.oneOf("GET"))), "bad key");
        var oversizedPolicy = new HashMap<String,FieldRule>();
        for (int i = 0; i < 33; i++) oversizedPolicy.put("k"+i, FieldRule.oneOf("GET"));
        rejects(() -> new DataGuard(oversizedPolicy), "policy bound");
        var literals = new String[]{"GET"};
        var copyGuard = new DataGuard(Map.of("method", FieldRule.oneOf(literals)));
        literals[0] = "POST";
        check(copyGuard.project(Map.of("method", "POST")).isEmpty(), "defensive literal copy");
        try { guard.project(Map.of("method", "GET")).put("secret", "test"); throw new AssertionError("immutable result"); }
        catch (UnsupportedOperationException expected) { }
        System.out.println("PASS: "+count+" shared cases and 13 additional checks");
    }
}
