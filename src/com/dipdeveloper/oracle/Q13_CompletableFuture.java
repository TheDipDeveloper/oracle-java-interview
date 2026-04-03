package com.dipdeveloper.oracle;

import java.util.*;
import java.util.concurrent.*;

/**
 * ============================================================
 * Q13 — CompletableFuture (Async Programming)
 * ============================================================
 * INTERVIEW QUESTION:
 *   "What is CompletableFuture? How is it better than Future?
 *    Explain supplyAsync, thenApply, thenCombine, and exceptionally."
 *
 * KEY POINTS TO COVER:
 *  1. Future (Java 5) — get() is BLOCKING; no callbacks; can't chain
 *  2. CompletableFuture (Java 8) — non-blocking pipeline, callbacks, composable
 *  3. supplyAsync  → run async task, returns value (uses ForkJoinPool by default)
 *  4. runAsync     → fire and forget, no return value
 *  5. thenApply    → transform result (sync, same thread pool)
 *  6. thenApplyAsync → transform result (new thread from pool)
 *  7. thenCombine  → combine two independent futures when both complete
 *  8. exceptionally / handle → error recovery
 *  9. allOf / anyOf → wait for multiple futures
 * ============================================================
 */
public class Q13_CompletableFuture {

    // ── Simulate async service calls ──────────────────────────────────────────
    static CompletableFuture<String> fetchUser(int id) {
        return CompletableFuture.supplyAsync(() -> {
            sleep(100);  // simulate DB call
            return "User_" + id;
        });
    }

    static CompletableFuture<String> fetchOrder(int userId) {
        return CompletableFuture.supplyAsync(() -> {
            sleep(150);  // simulate another DB call
            return "Order_for_" + userId;
        });
    }

    static CompletableFuture<Double> fetchStockPrice(String symbol) {
        return CompletableFuture.supplyAsync(() -> {
            sleep(200);
            if (symbol.equals("FAIL")) throw new RuntimeException("Stock API down");
            return symbol.equals("ORCL") ? 128.50 : 95.0;
        });
    }

    public static void main(String[] args) throws Exception {

        // ── Point 1: supplyAsync + thenApply (transform result) ─────────────
        CompletableFuture<String> userFuture = fetchUser(101)
            .thenApply(user -> user.toUpperCase())       // transform — same thread
            .thenApply(user -> "Processed: " + user);   // chain transform
        System.out.println(userFuture.get());

        // ── Point 2: thenAccept (consume result, no return) ──────────────────
        fetchUser(102)
            .thenAccept(user -> System.out.println("Consumed: " + user))
            .get();  // wait for completion

        // ── Point 3: thenCombine — two independent async tasks in parallel ───
        long start = System.currentTimeMillis();
        CompletableFuture<String> userF  = fetchUser(103);
        CompletableFuture<String> orderF = fetchOrder(103);
        // Both run in PARALLEL — total ~150ms not 100+150=250ms
        String combined = userF.thenCombine(orderF,
            (user, order) -> user + " | " + order).get();
        System.out.println("Combined (parallel): " + combined);
        System.out.println("Time: " + (System.currentTimeMillis() - start) + "ms (should be ~150)");

        // ── Point 4: thenCompose — sequential: result of one feeds the next ───
        // Different from thenCombine: SEQUENTIAL, not parallel
        String seqResult = fetchUser(104)
            .thenCompose(user -> fetchOrder(Integer.parseInt(user.split("_")[1])))
            .get();
        System.out.println("Sequential compose: " + seqResult);

        // ── Point 5: exceptionally — error recovery ───────────────────────────
        String result = fetchStockPrice("FAIL")
            .exceptionally(ex -> {
                System.out.println("Error: " + ex.getMessage());
                return -1.0;  // fallback value
            })
            .thenApply(price -> "Price: " + price)
            .get();
        System.out.println(result);  // Price: -1.0

        // ── Point 6: handle — processes both result AND exception ─────────────
        Double price = fetchStockPrice("ORCL")
            .handle((val, ex) -> ex != null ? -1.0 : val)
            .get();
        System.out.println("ORCL price: " + price);

        // ── Point 7: allOf — wait for ALL futures ────────────────────────────
        List<CompletableFuture<Double>> prices = List.of(
            fetchStockPrice("ORCL"),
            fetchStockPrice("JAVA")
        );
        CompletableFuture.allOf(prices.toArray(new CompletableFuture[0]))
            .thenRun(() -> System.out.println("All prices fetched!"))
            .get();

        // ── Point 8: anyOf — first to complete wins ───────────────────────────
        Object firstPrice = CompletableFuture.anyOf(
            fetchStockPrice("ORCL"),
            fetchStockPrice("JAVA")
        ).get();
        System.out.println("First price: " + firstPrice);
    }

    static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
