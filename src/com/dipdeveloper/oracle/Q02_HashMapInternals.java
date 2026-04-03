package com.dipdeveloper.oracle;

import java.util.*;

/**
 * ============================================================
 * Q02 — HashMap Internals
 * ============================================================
 * INTERVIEW QUESTION:
 *   "How does HashMap work internally in Java?
 *    What happens during a put() and get()? What is a hash collision?"
 *
 * KEY POINTS TO COVER:
 *  1. HashMap = array of buckets (Node[]) — default capacity 16
 *  2. index = (n - 1) & hash(key)  → determines bucket position
 *  3. Collision → same bucket → LinkedList (Java 7) → TreeNode if > 8 (Java 8)
 *  4. hashCode() + equals() contract: must override BOTH together
 *  5. Load Factor 0.75 → resize (double capacity) when 75% full
 *  6. Not thread-safe → use ConcurrentHashMap for multithreading
 * ============================================================
 */
public class Q02_HashMapInternals {

    // ── Bad key — hashCode() but no equals() ────────────────────────────────
    static class BadKey {
        int id;
        BadKey(int id) { this.id = id; }

        @Override
        public int hashCode() { return id; }
        // No equals() → two BadKey(1) objects are NOT equal → duplicates in map!
    }

    // ── Good key — both hashCode() AND equals() ──────────────────────────────
    static class GoodKey {
        int id;
        GoodKey(int id) { this.id = id; }

        @Override
        public int hashCode() { return Integer.hashCode(id); }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof GoodKey)) return false;
            return this.id == ((GoodKey) o).id;
        }
    }

    public static void main(String[] args) {

        // ── Point 1: Basic put / get flow ────────────────────────────────────
        Map<String, Integer> scores = new HashMap<>();
        scores.put("Alice", 95);   // hash("Alice") → bucket index → store Node
        scores.put("Bob",   88);
        scores.put("Alice", 100);  // same key → equals() matches → VALUE REPLACED
        System.out.println("Alice score (overwritten): " + scores.get("Alice")); // 100

        // ── Point 2: hashCode without equals — broken contract ─────────────
        Map<BadKey, String> badMap = new HashMap<>();
        badMap.put(new BadKey(1), "first");
        badMap.put(new BadKey(1), "second");  // same hash, but equals() not overridden
        System.out.println("BadKey map size (should be 1, but): " + badMap.size()); // 2 ← BUG

        // ── Point 3: hashCode + equals — correct ──────────────────────────
        Map<GoodKey, String> goodMap = new HashMap<>();
        goodMap.put(new GoodKey(1), "first");
        goodMap.put(new GoodKey(1), "second");  // equals() returns true → replace
        System.out.println("GoodKey map size (correct): " + goodMap.size());       // 1

        // ── Point 4: Java 8 treeify — LinkedList → Red-Black Tree ──────────
        // When bucket has > 8 entries AND total capacity >= 64
        // → converts LinkedList to TreeNode for O(log n) lookup
        // Tell interviewer: this optimizes worst-case from O(n) to O(log n)

        // ── Point 5: Load Factor & Resize ──────────────────────────────────
        // Default capacity 16, load factor 0.75
        // When size > 16 * 0.75 = 12 → resize to 32, rehash all entries
        // You can set initial capacity to avoid frequent resizing:
        Map<String, Integer> optimized = new HashMap<>(64, 0.75f); // known large dataset
        System.out.println("Optimized map created with initial capacity 64");

        // ── Point 6: Iteration order not guaranteed ─────────────────────────
        // Use LinkedHashMap for insertion order, TreeMap for sorted order
        Map<String, Integer> linked = new LinkedHashMap<>();
        linked.put("C", 3); linked.put("A", 1); linked.put("B", 2);
        System.out.print("LinkedHashMap order: ");
        linked.forEach((k, v) -> System.out.print(k + "=" + v + " ")); // C A B (insertion)
        System.out.println();

        Map<String, Integer> sorted = new TreeMap<>();
        sorted.put("C", 3); sorted.put("A", 1); sorted.put("B", 2);
        System.out.print("TreeMap order:       ");
        sorted.forEach((k, v) -> System.out.print(k + "=" + v + " ")); // A B C (sorted)
        System.out.println();
    }
}
