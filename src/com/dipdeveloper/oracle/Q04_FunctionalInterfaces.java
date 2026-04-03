package com.dipdeveloper.oracle;

import java.util.function.*;

/**
 * ============================================================
 * Q04 — Functional Interfaces & Lambda Expressions
 * ============================================================
 * INTERVIEW QUESTION:
 *   "What is a Functional Interface? What are the built-in ones in Java 8?
 *    How do lambda expressions relate to functional interfaces?"
 *
 * KEY POINTS TO COVER:
 *  1. @FunctionalInterface = exactly ONE abstract method (SAM type)
 *  2. Lambda = anonymous implementation of a functional interface
 *  3. Built-ins: Predicate<T>, Function<T,R>, Consumer<T>, Supplier<T>, BiFunction<T,U,R>
 *  4. Method references = shorthand lambda (4 types)
 *  5. Composing functions: andThen(), compose(), and(), or(), negate()
 * ============================================================
 */
public class Q04_FunctionalInterfaces {

    // ── Custom Functional Interface ──────────────────────────────────────────
    @FunctionalInterface
    interface Validator<T> {
        boolean validate(T value);
        // Can have default/static methods — still functional
        default Validator<T> and(Validator<T> other) {
            return value -> this.validate(value) && other.validate(value);
        }
    }

    public static void main(String[] args) {

        // ── 1. Predicate<T> — takes T, returns boolean ───────────────────────
        Predicate<String> notEmpty  = s -> !s.isEmpty();
        Predicate<String> longEnough = s -> s.length() >= 6;
        Predicate<String> strongPassword = notEmpty.and(longEnough);  // compose
        System.out.println("'abc' valid:      " + strongPassword.test("abc"));      // false
        System.out.println("'abc123' valid:   " + strongPassword.test("abc123"));   // true

        // ── 2. Function<T, R> — takes T, returns R ───────────────────────────
        Function<String, Integer> toLength  = String::length;         // method ref
        Function<Integer, String> toLabel   = n -> "Length: " + n;
        Function<String, String>  pipeline  = toLength.andThen(toLabel); // compose
        System.out.println(pipeline.apply("Dip Developer"));           // Length: 13

        // ── 3. Consumer<T> — takes T, returns void ───────────────────────────
        Consumer<String> printUpper = s -> System.out.println(s.toUpperCase());
        Consumer<String> printLower = s -> System.out.println(s.toLowerCase());
        Consumer<String> printBoth  = printUpper.andThen(printLower);  // chain
        printBoth.accept("Oracle");

        // ── 4. Supplier<T> — takes nothing, returns T ────────────────────────
        Supplier<String> greeting = () -> "Hello from Oracle Interview!";
        System.out.println(greeting.get());

        // ── 5. BiFunction<T, U, R> — two inputs, one output ─────────────────
        BiFunction<String, Integer, String> repeat = (s, n) -> s.repeat(n);
        System.out.println(repeat.apply("Java! ", 3));

        // ── 6. Custom Functional Interface ───────────────────────────────────
        Validator<Integer> positive   = n -> n > 0;
        Validator<Integer> lessThan100 = n -> n < 100;
        Validator<Integer> ageValidator = positive.and(lessThan100);
        System.out.println("Age 25 valid:  " + ageValidator.validate(25));   // true
        System.out.println("Age -1 valid:  " + ageValidator.validate(-1));   // false
        System.out.println("Age 150 valid: " + ageValidator.validate(150));  // false

        // ── 7. 4 Types of Method References ─────────────────────────────────
        // Type 1: Static method ref
        Function<String, Integer>  parse    = Integer::parseInt;     // ClassName::staticMethod
        // Type 2: Instance method ref on specific instance
        String prefix = "Hello_";
        Function<String, String>   prepend  = prefix::concat;       // instance::method
        // Type 3: Instance method ref on arbitrary instance of type
        Function<String, String>   toUpper  = String::toUpperCase;  // ClassName::instanceMethod
        // Type 4: Constructor ref
        Function<String, StringBuilder> newSb = StringBuilder::new; // ClassName::new

        System.out.println("parseInt:    " + parse.apply("42"));
        System.out.println("concat:      " + prepend.apply("World"));
        System.out.println("toUpperCase: " + toUpper.apply("oracle"));
        System.out.println("newSB:       " + newSb.apply("init"));
    }
}
