package com.dipdeveloper.oracle;

import java.util.*;
import java.util.function.*;

/**
 * ============================================================
 * Q15 — Design Patterns in Java (Singleton, Builder, Strategy, Observer)
 * ============================================================
 * INTERVIEW QUESTION:
 *   "Explain the Singleton pattern. How do you make it thread-safe?
 *    What is the Builder pattern and why is it better than telescoping constructors?"
 *
 * KEY POINTS TO COVER:
 *  1. Singleton — one instance, global access (thread-safe via enum or volatile DCL)
 *     Enum Singleton = simplest, handles serialization + reflection attacks
 *  2. Builder — step-by-step object construction, readable, avoids long constructors
 *  3. Strategy — algorithm family, swap at runtime (replaces if/else chains)
 *  4. Observer — publish/subscribe, decouple event producer from consumers
 *     (Java's EventListener, Spring's ApplicationEvent are Observer implementations)
 * ============================================================
 */
public class Q15_DesignPatterns {

    // ─────────────────────────────────────────────────────────────────────────
    // PATTERN 1: SINGLETON (Enum — best practice)
    // ─────────────────────────────────────────────────────────────────────────
    enum AppConfig {
        INSTANCE;

        private final Map<String, String> props = new HashMap<>();

        AppConfig() { props.put("env", "production"); props.put("version", "3.0"); }

        public String get(String key) { return props.getOrDefault(key, "unknown"); }

        // Enum Singleton advantages:
        // Thread-safe by JVM class loading, serialization-safe, reflection-safe
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PATTERN 2: BUILDER
    // ─────────────────────────────────────────────────────────────────────────
    static final class ApiRequest {
        private final String url;           // required
        private final String method;        // required
        private final Map<String, String> headers;
        private final String body;
        private final int timeoutSeconds;

        private ApiRequest(Builder b) {
            this.url            = b.url;
            this.method         = b.method;
            this.headers        = Collections.unmodifiableMap(b.headers);
            this.body           = b.body;
            this.timeoutSeconds = b.timeoutSeconds;
        }

        @Override public String toString() {
            return method + " " + url + " (timeout=" + timeoutSeconds + "s, headers=" + headers.size() + ")";
        }

        static class Builder {
            private final String url;
            private final String method;
            private Map<String, String> headers = new HashMap<>();
            private String body           = null;
            private int    timeoutSeconds = 30;   // default

            Builder(String url, String method) { this.url = url; this.method = method; }

            Builder header(String key, String value) { headers.put(key, value); return this; }
            Builder body(String body)                { this.body = body; return this; }
            Builder timeout(int seconds)             { this.timeoutSeconds = seconds; return this; }

            ApiRequest build() {
                if (url == null || url.isBlank()) throw new IllegalStateException("URL required");
                return new ApiRequest(this);
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PATTERN 3: STRATEGY (with Java 8 lambdas — no need for separate classes)
    // ─────────────────────────────────────────────────────────────────────────
    @FunctionalInterface
    interface SortStrategy {
        void sort(int[] array);
    }

    static class Sorter {
        private SortStrategy strategy;

        Sorter(SortStrategy strategy) { this.strategy = strategy; }

        void setStrategy(SortStrategy strategy) { this.strategy = strategy; }  // swap at runtime

        void sort(int[] array) { strategy.sort(array); }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // PATTERN 4: OBSERVER (simple pub/sub with Java 8 Consumer)
    // ─────────────────────────────────────────────────────────────────────────
    static class EventBus<T> {
        private final Map<String, List<Consumer<T>>> listeners = new HashMap<>();

        void subscribe(String event, Consumer<T> listener) {
            listeners.computeIfAbsent(event, k -> new ArrayList<>()).add(listener);
        }

        void publish(String event, T data) {
            listeners.getOrDefault(event, List.of()).forEach(l -> l.accept(data));
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // MAIN
    // ─────────────────────────────────────────────────────────────────────────
    public static void main(String[] args) {

        // ── Singleton ─────────────────────────────────────────────────────────
        AppConfig config = AppConfig.INSTANCE;
        System.out.println("Env: " + config.get("env"));
        System.out.println("Same instance: " + (AppConfig.INSTANCE == config)); // true

        // ── Builder ───────────────────────────────────────────────────────────
        ApiRequest request = new ApiRequest.Builder("https://api.oracle.com/users", "POST")
            .header("Authorization", "Bearer token123")
            .header("Content-Type", "application/json")
            .body("{\"name\":\"Alice\"}")
            .timeout(10)
            .build();
        System.out.println("Request: " + request);

        // ── Strategy — swap algorithm at runtime ───────────────────────────────
        int[] data = {5, 2, 8, 1, 9, 3};

        // Strategy 1: bubble sort (lambda)
        SortStrategy bubble = arr -> {
            for (int i = 0; i < arr.length - 1; i++)
                for (int j = 0; j < arr.length - i - 1; j++)
                    if (arr[j] > arr[j+1]) { int t = arr[j]; arr[j] = arr[j+1]; arr[j+1] = t; }
        };

        // Strategy 2: JDK sort (method reference via Arrays.sort — note: sorts in place)
        SortStrategy jdkSort = Arrays::sort;

        Sorter sorter = new Sorter(bubble);
        sorter.sort(data);
        System.out.println("Bubble sort: " + Arrays.toString(data));

        sorter.setStrategy(jdkSort);  // runtime swap
        int[] data2 = {9, 1, 7, 3, 5};
        sorter.sort(data2);
        System.out.println("JDK sort:    " + Arrays.toString(data2));

        // ── Observer (EventBus) ────────────────────────────────────────────────
        EventBus<String> bus = new EventBus<>();

        bus.subscribe("user.created", name -> System.out.println("Email sent to: " + name));
        bus.subscribe("user.created", name -> System.out.println("Audit logged:  " + name));
        bus.subscribe("user.deleted", name -> System.out.println("Cleanup for:   " + name));

        bus.publish("user.created", "alice@oracle.com");  // triggers 2 listeners
        bus.publish("user.deleted", "bob@oracle.com");    // triggers 1 listener
    }
}
