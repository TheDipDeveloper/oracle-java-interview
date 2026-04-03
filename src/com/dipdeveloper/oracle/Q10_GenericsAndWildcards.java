package com.dipdeveloper.oracle;

import java.util.*;

/**
 * ============================================================
 * Q10 — Generics & Wildcards
 * ============================================================
 * INTERVIEW QUESTION:
 *   "What are generics in Java? Explain ? extends T vs ? super T.
 *    What is type erasure?"
 *
 * KEY POINTS TO COVER:
 *  1. Generics provide compile-time type safety — avoid casting, ClassCastException
 *  2. <T>           — unbounded type parameter (any type)
 *  3. <? extends T> — upper bounded wildcard — READ only (Producer Extends)
 *  4. <? super T>   — lower bounded wildcard — WRITE safe (Consumer Super)
 *  5. PECS rule: Producer Extends, Consumer Super
 *  6. Type Erasure — generics are compile-time only; at runtime, all <T> becomes Object
 * ============================================================
 */
public class Q10_GenericsAndWildcards {

    // ── Generic class ─────────────────────────────────────────────────────────
    static class Box<T> {
        private T value;
        Box(T value) { this.value = value; }
        T get() { return value; }

        @Override public String toString() { return "Box[" + value + "]"; }
    }

    // ── Generic method ────────────────────────────────────────────────────────
    static <T extends Comparable<T>> T max(T a, T b) {
        return a.compareTo(b) >= 0 ? a : b;
    }

    // ── PECS: Producer Extends — READ items from collection ──────────────────
    static double sumOfList(List<? extends Number> list) {
        // list can be List<Integer>, List<Double>, List<Float>
        // We can READ numbers — can't ADD (what type would we add? unknown subtype)
        double sum = 0;
        for (Number n : list) { sum += n.doubleValue(); }
        return sum;
        // list.add(3.14);  // ← COMPILE ERROR — can't add to ? extends T
    }

    // ── PECS: Consumer Super — WRITE items into collection ───────────────────
    static void addNumbers(List<? super Integer> list) {
        // list can be List<Integer>, List<Number>, List<Object>
        // We can ADD integers — can't READ as specific type (only Object)
        list.add(1); list.add(2); list.add(3);
        // Integer x = list.get(0);  // ← COMPILE ERROR — returns Object, not Integer
    }

    public static void main(String[] args) {

        // ── Point 1: Generic class usage ──────────────────────────────────────
        Box<String>  strBox = new Box<>("Oracle");
        Box<Integer> intBox = new Box<>(42);
        System.out.println(strBox + " | " + intBox);

        // Without generics: Object box — need cast, risk ClassCastException
        // String val = (String) rawBox.get();  ← runtime risk

        // ── Point 2: Generic method ───────────────────────────────────────────
        System.out.println("max(3, 7):        " + max(3, 7));
        System.out.println("max(\"Apple\",\"Mango\"): " + max("Apple", "Mango"));

        // ── Point 3: ? extends Number (upper bounded) ─────────────────────────
        List<Integer> ints    = List.of(1, 2, 3);
        List<Double>  doubles = List.of(1.1, 2.2, 3.3);
        System.out.println("Sum of ints:    " + sumOfList(ints));
        System.out.println("Sum of doubles: " + sumOfList(doubles));

        // ── Point 4: ? super Integer (lower bounded) ──────────────────────────
        List<Number> numbers = new ArrayList<>();
        addNumbers(numbers);  // adds 1, 2, 3 as Integer into List<Number>
        System.out.println("Numbers after addNumbers: " + numbers);

        // ── Point 5: Type Erasure ─────────────────────────────────────────────
        Box<String>  strBox2 = new Box<>("hello");
        Box<Integer> intBox2 = new Box<>(42);
        // At runtime, both are just "Box" — generics are erased
        System.out.println("Same class at runtime: " + (strBox2.getClass() == intBox2.getClass())); // true
        // This is why you CAN'T do: new T() or T.class or instanceof Box<String>

        // ── Point 6: Bounded type parameter ──────────────────────────────────
        System.out.println("max works on any Comparable: " + max(3.14, 2.71));

        // ── PECS summary ──────────────────────────────────────────────────────
        System.out.println("\nPECS rule:");
        System.out.println("? extends T → use when producing (reading) values");
        System.out.println("? super T   → use when consuming (writing) values");
    }
}
