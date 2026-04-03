package com.dipdeveloper.oracle;

import java.util.*;
import java.util.stream.*;

/**
 * ============================================================
 * Q03 — Java 8 Streams API
 * ============================================================
 * INTERVIEW QUESTION:
 *   "What is the Stream API? Explain intermediate vs terminal operations.
 *    What is lazy evaluation in streams?"
 *
 * KEY POINTS TO COVER:
 *  1. Stream = pipeline: Source → Intermediate ops → Terminal op
 *  2. Intermediate ops are LAZY — nothing runs until terminal op fires
 *  3. filter / map / flatMap / sorted / distinct / limit / skip
 *  4. Terminal ops: collect / forEach / reduce / count / findFirst / anyMatch
 *  5. Stream can only be consumed ONCE — second terminal op throws exception
 *  6. parallelStream() — fork-join pool — use for CPU-heavy, stateless ops
 * ============================================================
 */
public class Q03_Java8StreamsAPI {

    record Employee(String name, String dept, double salary) {}

    public static void main(String[] args) {

        List<Employee> employees = List.of(
            new Employee("Alice",   "Engineering", 120000),
            new Employee("Bob",     "Engineering",  95000),
            new Employee("Charlie", "HR",           70000),
            new Employee("Diana",   "Engineering", 130000),
            new Employee("Eve",     "HR",           65000)
        );

        // ── Point 1: filter + map + collect ──────────────────────────────────
        List<String> highEarners = employees.stream()
            .filter(e -> e.salary() > 90000)          // intermediate — lazy
            .map(Employee::name)                        // intermediate — lazy
            .sorted()                                   // intermediate — lazy
            .collect(Collectors.toList());              // terminal — NOW executes pipeline
        System.out.println("High earners (>90k): " + highEarners);

        // ── Point 2: reduce — aggregate to single value ───────────────────
        double totalSalary = employees.stream()
            .mapToDouble(Employee::salary)
            .reduce(0, Double::sum);  // identity + accumulator
        System.out.println("Total salary: " + totalSalary);

        // ── Point 3: groupingBy — group employees by department ──────────
        Map<String, List<Employee>> byDept = employees.stream()
            .collect(Collectors.groupingBy(Employee::dept));
        byDept.forEach((dept, emps) ->
            System.out.println(dept + " → " + emps.stream().map(Employee::name).toList()));

        // ── Point 4: findFirst vs findAny ────────────────────────────────
        // findFirst — deterministic, respects encounter order
        // findAny   — non-deterministic, faster in parallel streams
        Optional<Employee> first = employees.stream()
            .filter(e -> e.dept().equals("HR"))
            .findFirst();
        System.out.println("First HR employee: " + first.map(Employee::name).orElse("None"));

        // ── Point 5: flatMap — flatten nested collections ─────────────────
        List<List<Integer>> nested = List.of(List.of(1, 2), List.of(3, 4), List.of(5));
        List<Integer> flat = nested.stream()
            .flatMap(Collection::stream)   // flattens List<List<T>> → Stream<T>
            .collect(Collectors.toList());
        System.out.println("flatMap result: " + flat);  // [1, 2, 3, 4, 5]

        // ── Point 6: Stream consumed only once ───────────────────────────
        Stream<Employee> stream = employees.stream().filter(e -> e.salary() > 100000);
        long count = stream.count();    // terminal op — stream is now CLOSED
        System.out.println("High salary count: " + count);
        // stream.findFirst(); // ← throws IllegalStateException: stream already operated upon

        // ── Point 7: parallelStream ───────────────────────────────────────
        // Use for stateless, CPU-heavy operations on large datasets
        // Avoid for I/O-bound tasks or when order matters
        double avgSalary = employees.parallelStream()
            .mapToDouble(Employee::salary)
            .average()
            .orElse(0);
        System.out.printf("Average salary (parallel): %.0f%n", avgSalary);
    }
}
