package com.dipdeveloper.oracle;

import java.util.*;
import java.util.concurrent.*;

/**
 * ============================================================
 * Q07 — ConcurrentHashMap vs HashMap vs Hashtable
 * ============================================================
 * INTERVIEW QUESTION:
 *   "What is the difference between HashMap, Hashtable, and ConcurrentHashMap?
 *    How does ConcurrentHashMap achieve thread safety without locking the whole map?"
 *
 * KEY POINTS TO COVER:
 *  1. HashMap        — NOT thread-safe, allows null key+value, fastest
 *  2. Hashtable      — thread-safe (synchronized every method), NO null, LEGACY
 *  3. ConcurrentHashMap — thread-safe, NO null, segment/bucket-level locking (Java 8: CAS)
 *  4. ConcurrentHashMap Java 8: bucket-level synchronization + CAS operations
 *     → read operations are NON-BLOCKING (no lock at all)
 *     → write locks only the specific bucket, not the whole map
 *  5. computeIfAbsent / merge / putIfAbsent — atomic compound operations
 * ============================================================
 */
public class Q07_ConcurrentCollections {

    public static void main(String[] args) throws InterruptedException {

        // ── Point 1: HashMap race condition demo ─────────────────────────────
        // (We simulate rather than actually causing data corruption in demo)
        Map<String, Integer> hashMap = new HashMap<>();
        // Multiple threads doing hashMap.put() concurrently → data loss, infinite loop possible

        // ── Point 2: ConcurrentHashMap — safe atomic operations ──────────────
        ConcurrentHashMap<String, Integer> wordCount = new ConcurrentHashMap<>();

        // putIfAbsent — atomic check-then-act (no race condition)
        wordCount.putIfAbsent("java", 0);
        wordCount.putIfAbsent("java", 99); // ignored — key already present
        System.out.println("putIfAbsent: " + wordCount.get("java")); // 0

        // computeIfAbsent — init with computed value if missing
        wordCount.computeIfAbsent("spring", k -> 0);
        System.out.println("computeIfAbsent: " + wordCount.get("spring")); // 0

        // merge — atomic increment (thread-safe counter pattern)
        String[] words = {"java", "spring", "java", "oracle", "java", "spring"};
        for (String word : words) {
            wordCount.merge(word, 1, Integer::sum);  // atomic: init to 1 OR add 1
        }
        System.out.println("Word counts: " + wordCount);

        // ── Point 3: Concurrent threads updating safely ───────────────────────
        ConcurrentHashMap<String, Integer> sharedMap = new ConcurrentHashMap<>();
        sharedMap.put("counter", 0);

        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                sharedMap.merge("counter", 1, Integer::sum); // atomic
            }
        });
        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                sharedMap.merge("counter", 1, Integer::sum); // atomic
            }
        });
        t1.start(); t2.start();
        t1.join();  t2.join();
        System.out.println("ConcurrentHashMap counter (expect 2000): " + sharedMap.get("counter"));

        // ── Point 4: Null policy ─────────────────────────────────────────────
        Map<String, String> hm = new HashMap<>();
        hm.put(null, "nullKeyValue");             // OK in HashMap
        hm.put("key", null);                      // OK in HashMap
        System.out.println("HashMap null key: " + hm.get(null));

        try {
            ConcurrentHashMap<String, String> chm = new ConcurrentHashMap<>();
            chm.put(null, "value");               // NullPointerException!
        } catch (NullPointerException e) {
            System.out.println("ConcurrentHashMap rejects null key → NPE (by design)");
        }

        // ── Point 5: size() is NOT strongly consistent in CHM ────────────────
        // size() returns a snapshot — not guaranteed accurate under heavy writes
        // Use mappingCount() for large maps (returns long, more accurate)
        System.out.println("Safe size via mappingCount: " + sharedMap.mappingCount());

        // ── Comparison Table (for verbal explanation) ────────────────────────
        System.out.println("\n--- Comparison ---");
        System.out.println("HashMap:          Not thread-safe | null key+val OK  | Fastest");
        System.out.println("Hashtable:        Thread-safe     | No null          | LEGACY — don't use");
        System.out.println("ConcurrentHashMap: Thread-safe   | No null          | Best for concurrent use");
    }
}
