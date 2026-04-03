package com.dipdeveloper.oracle;

import java.io.*;
import java.util.*;

/**
 * ============================================================
 * Q09 — Exception Handling
 * ============================================================
 * INTERVIEW QUESTION:
 *   "What is the difference between checked and unchecked exceptions?
 *    What is try-with-resources? What is the exception hierarchy?"
 *
 * KEY POINTS TO COVER:
 *  1. Hierarchy: Throwable → Error | Exception
 *               Exception → RuntimeException (unchecked) | checked exceptions
 *  2. Checked:   must declare (throws) or handle (try/catch) — compile-time enforced
 *  3. Unchecked: RuntimeException subclasses — compiler doesn't force handling
 *  4. Error:     JVM-level, don't catch (OutOfMemoryError, StackOverflowError)
 *  5. try-with-resources — AutoCloseable, closes resource even on exception
 *  6. Multi-catch (Java 7+): catch (IOException | SQLException e)
 *  7. finally always runs (even after return), except System.exit()
 * ============================================================
 */
public class Q09_ExceptionHandling {

    // ── Custom checked exception ──────────────────────────────────────────────
    static class InsufficientFundsException extends Exception {
        private final double amount;
        InsufficientFundsException(double amount) {
            super("Insufficient funds: need " + amount + " more");
            this.amount = amount;
        }
        double getAmount() { return amount; }
    }

    // ── Custom unchecked exception ───────────────────────────────────────────
    static class InvalidAccountException extends RuntimeException {
        InvalidAccountException(String msg) { super(msg); }
    }

    // ── Method with checked exception ────────────────────────────────────────
    static double withdraw(double balance, double amount) throws InsufficientFundsException {
        if (amount <= 0) throw new InvalidAccountException("Amount must be positive");
        if (amount > balance) throw new InsufficientFundsException(amount - balance);
        return balance - amount;
    }

    public static void main(String[] args) {

        // ── Point 1: Checked exception handling ──────────────────────────────
        try {
            double newBalance = withdraw(100.0, 150.0);
            System.out.println("New balance: " + newBalance);
        } catch (InsufficientFundsException e) {
            System.out.println("Caught checked: " + e.getMessage());
            System.out.println("Short by: " + e.getAmount());
        }

        // ── Point 2: Unchecked exception (RuntimeException) ─────────────────
        try {
            withdraw(-50, 100);
        } catch (InvalidAccountException e) {   // runtime — optional to catch
            System.out.println("Caught unchecked: " + e.getMessage());
        } catch (InsufficientFundsException e) {
            System.out.println("This won't execute");
        }

        // ── Point 3: Multi-catch (Java 7+) ───────────────────────────────────
        try {
            String[] arr = new String[2];
            arr[5] = "test";  // ArrayIndexOutOfBoundsException
        } catch (ArrayIndexOutOfBoundsException | NullPointerException e) {
            System.out.println("Multi-catch: " + e.getClass().getSimpleName());
        }

        // ── Point 4: try-with-resources — auto-closes AutoCloseable ──────────
        // Without try-with-resources, you must close in finally (error-prone)
        // With it: resource.close() called automatically even on exception
        try (MockResource resource = new MockResource("DB Connection")) {
            resource.use();
            System.out.println("Resource used successfully");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        // resource.close() called here automatically — "DB Connection closed"

        // ── Point 5: finally always runs ─────────────────────────────────────
        System.out.println("Value: " + demoFinally());

        // ── Point 6: Exception chaining — preserve root cause ─────────────────
        try {
            try {
                int[] arr = new int[0];
                int x = arr[0]; // ArrayIndexOutOfBoundsException
            } catch (ArrayIndexOutOfBoundsException e) {
                throw new RuntimeException("Service layer error", e); // wrap with cause
            }
        } catch (RuntimeException e) {
            System.out.println("Wrapped: " + e.getMessage());
            System.out.println("Cause:   " + e.getCause().getClass().getSimpleName());
        }
    }

    static int demoFinally() {
        try {
            return 1;    // return scheduled
        } finally {
            System.out.println("finally runs before actual return");
            // return 2; // ← if uncommented, overrides the try's return! Avoid this
        }
    }

    // ── Mock AutoCloseable resource ───────────────────────────────────────────
    static class MockResource implements AutoCloseable {
        String name;
        MockResource(String name) {
            this.name = name;
            System.out.println(name + " opened");
        }
        void use() { System.out.println(name + " in use"); }

        @Override
        public void close() { System.out.println(name + " closed"); }
    }
}
