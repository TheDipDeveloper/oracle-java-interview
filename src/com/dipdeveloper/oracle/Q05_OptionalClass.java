package com.dipdeveloper.oracle;

import java.util.*;
import java.util.stream.*;

/**
 * ============================================================
 * Q05 — Optional<T>
 * ============================================================
 * INTERVIEW QUESTION:
 *   "What is Optional in Java 8? How does it help with NullPointerException?
 *    What is the difference between orElse() and orElseGet()?"
 *
 * KEY POINTS TO COVER:
 *  1. Optional = container that may or may not hold a value — explicit null handling
 *  2. Optional.of()        → throws NPE if null (use when you're SURE it's non-null)
 *  3. Optional.ofNullable() → safe, wraps null as empty Optional
 *  4. Optional.empty()     → explicitly empty
 *  5. orElse()    → ALWAYS evaluates the default (even if value present)
 *     orElseGet() → LAZY — only evaluates Supplier if empty (prefer this)
 *  6. map() / flatMap() / filter() for transformation without null checks
 *  7. Never use Optional as a method parameter or field — only return type
 * ============================================================
 */
public class Q05_OptionalClass {

    record User(String name, String email) {}

    static Optional<User> findUserById(int id) {
        Map<Integer, User> db = Map.of(
            1, new User("Alice", "alice@oracle.com"),
            2, new User("Bob", null)  // email can be null
        );
        return Optional.ofNullable(db.get(id));  // safe wrap
    }

    public static void main(String[] args) {

        // ── Point 1: of vs ofNullable ────────────────────────────────────────
        Optional<String> safe    = Optional.ofNullable(null); // empty, no NPE
        Optional<String> present = Optional.of("Oracle");     // has value
        // Optional.of(null); // ← throws NullPointerException immediately

        // ── Point 2: isPresent / isEmpty / ifPresent ─────────────────────────
        System.out.println("safe.isEmpty():    " + safe.isEmpty());       // true
        System.out.println("present.isPresent(): " + present.isPresent()); // true
        present.ifPresent(v -> System.out.println("Value: " + v));

        // ── Point 3: orElse vs orElseGet ─────────────────────────────────────
        // orElse ALWAYS calls the expression — even if value is present (expensive if DB call)
        String v1 = safe.orElse(expensiveDefault());         // expensiveDefault() called
        // orElseGet is LAZY — only calls Supplier when Optional is empty
        String v2 = safe.orElseGet(() -> expensiveDefault()); // same here, but lazy
        String v3 = present.orElse(expensiveDefault());      // expensiveDefault() STILL called!
        String v4 = present.orElseGet(() -> expensiveDefault()); // NOT called — value present
        System.out.println("v3=" + v3 + " | v4=" + v4);

        // ── Point 4: map + filter — chain without null checks ─────────────────
        Optional<User> user1 = findUserById(1);
        String emailDomain = user1
            .map(User::email)                          // Optional<String> (could be empty)
            .filter(e -> e.contains("@"))
            .map(e -> e.split("@")[1])
            .orElse("No domain");
        System.out.println("Email domain: " + emailDomain);  // oracle.com

        // User 2 has null email — Optional handles gracefully
        String domain2 = findUserById(2)
            .map(User::email)
            .map(e -> e.split("@")[1])
            .orElse("No email");
        System.out.println("User 2 domain: " + domain2);     // No email — no NPE

        // ── Point 5: orElseThrow ────────────────────────────────────────────
        try {
            findUserById(99).orElseThrow(() -> new RuntimeException("User not found"));
        } catch (RuntimeException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        // ── Point 6: Optional in Streams ────────────────────────────────────
        // Java 9+: Optional.stream() lets you use Optional inside flatMap
        List<Optional<User>> optionals = List.of(findUserById(1), findUserById(99), findUserById(2));
        List<String> names = optionals.stream()
            .flatMap(Optional::stream)   // unwrap non-empty optionals
            .map(User::name)
            .collect(Collectors.toList());
        System.out.println("Present users: " + names);  // [Alice, Bob]
    }

    static String expensiveDefault() {
        // Imagine this queries a database — you don't want it called unnecessarily
        return "default@fallback.com";
    }
}
