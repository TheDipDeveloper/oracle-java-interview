package com.dipdeveloper.oracle;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * ============================================================
 * Q08 — volatile, synchronized & Atomic Classes
 * ============================================================
 * INTERVIEW QUESTION:
 *   "What is the volatile keyword? How does it differ from synchronized?
 *    When would you use volatile vs AtomicInteger?"
 *
 * KEY POINTS TO COVER:
 *  1. Every thread has its own CPU cache copy of variables
 *     volatile → forces reads/writes directly to main memory (visibility guarantee)
 *  2. volatile does NOT guarantee atomicity — i++ is NOT atomic (read-modify-write)
 *  3. synchronized → guarantees BOTH visibility AND atomicity
 *  4. AtomicInteger / AtomicLong → lock-free atomic operations via CAS
 *  5. Use volatile for: simple flags (stop signal), double-checked locking
 *  6. Use synchronized for: compound actions (check-then-act, multi-step updates)
 * ============================================================
 */
public class Q08_VolatileAndSynchronized {

    // ── volatile flag — used as stop signal between threads ──────────────────
    static volatile boolean running = true;  // without volatile, worker may cache 'true' forever

    // ── Counter comparison ────────────────────────────────────────────────────
    static int              unsafeCount   = 0;
    static volatile int     volatileCount = 0;  // visible, but NOT atomic for ++
    static final Object     lock          = new Object();
    static int              syncCount     = 0;
    static AtomicInteger    atomicCount   = new AtomicInteger(0);

    public static void main(String[] args) throws InterruptedException {

        // ── Point 1: volatile flag — correct stop signal ─────────────────────
        Thread worker = new Thread(() -> {
            int iterations = 0;
            while (running) { iterations++; if (iterations > 10_000_000) break; }
            System.out.println("Worker stopped after " + iterations + " iterations");
        });
        worker.start();
        Thread.sleep(10);
        running = false;  // volatile write → immediately visible to worker thread
        worker.join();

        // ── Point 2: unsafe counter (no sync) — likely wrong result ──────────
        int THREADS = 5, OPS = 1000;
        Thread[] threads = new Thread[THREADS];

        for (int i = 0; i < THREADS; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < OPS; j++) {
                    unsafeCount++;    // NOT atomic: read → increment → write (race condition)
                    volatileCount++;  // volatile = visible, but still not atomic for ++
                }
            });
        }
        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();
        System.out.println("Expected:        " + (THREADS * OPS));
        System.out.println("Unsafe count:    " + unsafeCount    + "  ← data race");
        System.out.println("Volatile count:  " + volatileCount  + "  ← still wrong! ++ not atomic");

        // ── Point 3: synchronized — correct but slower ───────────────────────
        for (int i = 0; i < THREADS; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < OPS; j++) {
                    synchronized (lock) { syncCount++; }  // atomic via monitor lock
                }
            });
        }
        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();
        System.out.println("Synchronized:    " + syncCount + "  ← correct");

        // ── Point 4: AtomicInteger — lock-free, fastest for simple counters ──
        for (int i = 0; i < THREADS; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < OPS; j++) {
                    atomicCount.incrementAndGet();  // CAS — atomic, no lock
                }
            });
        }
        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();
        System.out.println("AtomicInteger:   " + atomicCount.get() + "  ← correct and fast");

        // ── Point 5: Double-checked locking — correct use of volatile ─────────
        System.out.println("\nSingleton instance: " + LazySingleton.getInstance());

        // ── Summary for interviewer ───────────────────────────────────────────
        System.out.println("\n--- When to use what ---");
        System.out.println("volatile:    Simple flag/state visibility (1 write, many reads)");
        System.out.println("synchronized: Compound actions, multi-step critical section");
        System.out.println("AtomicXxx:   Single variable counters/references — lock-free");
    }

    // ── Double-checked locking (correct pattern — requires volatile) ──────────
    static class LazySingleton {
        private static volatile LazySingleton instance;  // volatile REQUIRED here

        private LazySingleton() {}

        public static LazySingleton getInstance() {
            if (instance == null) {                  // first check (no lock)
                synchronized (LazySingleton.class) {
                    if (instance == null) {          // second check (with lock)
                        instance = new LazySingleton();
                    }
                }
            }
            return instance;
        }

        @Override public String toString() { return "LazySingleton@" + Integer.toHexString(hashCode()); }
    }
}
