package com.dipdeveloper.oracle;

/**
 * ============================================================
 * Q01 — String Immutability & String Pool
 * ============================================================
 * INTERVIEW QUESTION:
 *   "Why is String immutable in Java? What is the String Pool?
 *    What happens when you use == vs .equals() on Strings?"
 *
 * KEY POINTS TO COVER:
 *  1. String is immutable → stored safely in String Pool (Heap PermGen → Java 8+ Heap)
 *  2. new String("hello") → always creates object on Heap, NOT in pool
 *  3. String literal "hello" → JVM checks pool first (flyweight pattern)
 *  4. intern() → forces a string into the pool
 *  5. == compares references; .equals() compares content
 *  6. Why immutable? Thread-safe, hashcode caching, security (ClassLoader, passwords)
 * ============================================================
 * RUN WITH: javac Q01_StringImmutabilityAndPool.java && java Q01_StringImmutabilityAndPool
 * ============================================================
 */
public class Q01_StringImmutabilityAndPool {

    public static void main(String[] args) {

        // ── Point 1: String literals go into the Pool ──────────────────────────
        String s1 = "hello";   // stored in String Pool
        String s2 = "hello";   // same reference from Pool

        System.out.println("== on literals (same pool ref): " + (s1 == s2));       // true
        System.out.println(".equals on literals:             " + s1.equals(s2));    // true

        // ── Point 2: new String() bypasses the Pool ─────────────────────────────
        String s3 = new String("hello");  // new object on Heap — NOT in pool
        System.out.println("== literal vs new String():     " + (s1 == s3));        // false
        System.out.println(".equals literal vs new String(): " + s1.equals(s3));    // true

        // ── Point 3: intern() forces string into Pool ───────────────────────────
        String s4 = s3.intern();           // returns pool reference
        System.out.println("== after intern():              " + (s1 == s4));        // true

        // ── Point 4: Immutability — modification creates new object ─────────────
        String original = "Dip";
        String modified = original.concat(" Developer");  // original is UNCHANGED
        System.out.println("Original after concat:  " + original);   // Dip
        System.out.println("Modified:               " + modified);   // Dip Developer

        // ── Point 5: Why immutable? — Thread safety example ─────────────────────
        // Strings used as HashMap keys — hashcode cached after first compute
        // If mutable, changing key after insertion = data loss in Map
        String key = "user_101";
        int hashBefore = key.hashCode();
        // key = "user_102"; // ← compiler won't stop you reassigning the variable
        //  but the original "user_101" object in pool is unchanged
        System.out.println("Hash stable (immutability):     " + (key.hashCode() == hashBefore)); // true

        // ── Point 6: StringBuilder for mutations ────────────────────────────────
        // Tell interviewer: use StringBuilder for string building in loops
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= 3; i++) {
            sb.append("Q").append(i).append(" ");  // single object, no pool overhead
        }
        System.out.println("StringBuilder result: " + sb.toString());
    }
}
