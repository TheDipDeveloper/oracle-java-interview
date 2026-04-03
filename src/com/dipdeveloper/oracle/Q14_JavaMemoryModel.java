package com.dipdeveloper.oracle;

import java.util.*;
import java.lang.ref.*;

/**
 * ============================================================
 * Q14 — Java Memory Model: Stack, Heap & Garbage Collection
 * ============================================================
 * INTERVIEW QUESTION:
 *   "Explain the difference between Stack and Heap memory in Java.
 *    How does Garbage Collection work? What causes memory leaks?"
 *
 * KEY POINTS TO COVER:
 *  1. Stack — per-thread, LIFO, stores: method frames, local variables, references
 *     Fast allocation/deallocation (just move SP), small (512KB–1MB default)
 *  2. Heap — shared across threads, stores all OBJECTS, larger
 *     Young Gen (Eden + Survivor) → Old Gen → Metaspace (class metadata, Java 8+)
 *  3. GC process:
 *     Minor GC → cleans Young Gen (fast, ~ms)
 *     Major/Full GC → cleans Old Gen (slow, stop-the-world)
 *  4. GC roots: local vars, static fields, JNI refs, active threads
 *  5. Memory leaks: static collections, listeners not removed, long-lived caches
 *  6. Reference types: Strong > Soft > Weak > Phantom
 *     WeakHashMap — key GC'd when no strong reference → entry removed automatically
 * ============================================================
 */
public class Q14_JavaMemoryModel {

    // ── Simulating common memory leak pattern ────────────────────────────────
    static List<byte[]> staticLeak = new ArrayList<>();  // grows forever if not cleared

    public static void main(String[] args) {

        // ── Point 1: Stack vs Heap ────────────────────────────────────────────
        // On STACK: int x, String ref (the reference variable itself)
        // On HEAP:  the String object, the actual data

        int x = 42;                    // primitive → directly on stack
        String s = "hello";           // reference on stack → object in String Pool (Heap)
        String obj = new String("hi");// reference on stack → new object on Heap

        System.out.println("x (stack primitive): " + x);
        System.out.println("s (stack ref → heap pool): " + s);
        System.out.println("obj (stack ref → heap):    " + obj);

        // ── Point 2: Object lifecycle ─────────────────────────────────────────
        createAndAbandon();  // objects created in method → eligible for GC after return

        // ── Point 3: GC eligibility — nulling reference ───────────────────────
        List<String> list = new ArrayList<>();
        list.add("data1");
        list.add("data2");
        list = null;  // original ArrayList now unreachable → eligible for GC
        // GC may or may not collect it immediately — non-deterministic

        System.gc();  // suggest GC — JVM may ignore this (never rely on it!)
        System.out.println("GC suggested (non-deterministic)");

        // ── Point 4: WeakReference — GC-friendly caching ─────────────────────
        String strongRef = new String("important");
        WeakReference<String> weakRef = new WeakReference<>(strongRef);

        System.out.println("Before GC hint - weakRef: " + weakRef.get()); // "important"
        strongRef = null;  // remove strong reference
        System.gc();
        // After GC, weak reference may return null (eligible for collection)
        System.out.println("After strong ref nulled - weakRef: " + weakRef.get()); // may be null

        // ── Point 5: WeakHashMap — auto-cleanup cache ──────────────────────────
        WeakHashMap<String, String> cache = new WeakHashMap<>();
        String key1 = new String("user_101");
        cache.put(key1, "UserData");
        System.out.println("Cache before GC: " + cache.size()); // 1

        key1 = null;   // key has no more strong reference
        System.gc();
        Thread.yield();
        System.out.println("Cache after key GC: " + cache.size()); // 0 (eventually)

        // ── Point 6: Common memory leak — static collection ───────────────────
        // DON'T DO THIS in production without bounds/eviction:
        // staticLeak.add(new byte[1_000_000]);  // OutOfMemoryError over time

        // FIX: use bounded cache (LRU), or WeakHashMap, or Caffeine with eviction
        System.out.println("Memory leak pattern: static List without eviction = OOM");

        // ── Point 7: PermGen → Metaspace (Java 8) ─────────────────────────────
        // Pre Java 8: class metadata in PermGen → OutOfMemoryError: PermGen space
        // Java 8+:    class metadata in Metaspace (native memory, auto-grows)
        //             -XX:MaxMetaspaceSize=256m to set a limit
        System.out.println("\nMetaspace: native memory, no PermGen OOM in Java 8+");
        System.out.println("Tune with: -Xms512m -Xmx2g -XX:MaxMetaspaceSize=256m");

        // ── Point 8: Memory flags for reference ──────────────────────────────
        System.out.println("\nKey JVM flags:");
        System.out.println("-Xms → initial heap size");
        System.out.println("-Xmx → max heap size");
        System.out.println("-Xss → thread stack size");
        System.out.println("-XX:+UseG1GC → G1 garbage collector (default Java 9+)");
    }

    static void createAndAbandon() {
        // These objects are created on the Heap
        List<String> temp = new ArrayList<>();
        for (int i = 0; i < 100; i++) temp.add("item_" + i);
        // Method returns → 'temp' reference off stack → List eligible for GC
    }
}
