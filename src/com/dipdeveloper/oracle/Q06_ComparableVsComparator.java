package com.dipdeveloper.oracle;

import java.util.*;

/**
 * ============================================================
 * Q06 — Comparable vs Comparator
 * ============================================================
 * INTERVIEW QUESTION:
 *   "What is the difference between Comparable and Comparator?
 *    When would you use one over the other?"
 *
 * KEY POINTS TO COVER:
 *  1. Comparable → natural ordering, implemented BY the class (compareTo)
 *     Comparator → external ordering, implemented OUTSIDE class (compare)
 *  2. Comparable: java.lang.Comparable<T>, one sort order, modifies the class
 *  3. Comparator: java.util.Comparator<T>, multiple sort orders, no class change
 *  4. Java 8: Comparator.comparing(), thenComparing(), reversed()
 *  5. Contract: compareTo returns negative / zero / positive
 * ============================================================
 */
public class Q06_ComparableVsComparator {

    // ── Comparable — natural order is by salary ──────────────────────────────
    static class Employee implements Comparable<Employee> {
        String name;
        String dept;
        double salary;

        Employee(String name, String dept, double salary) {
            this.name = name; this.dept = dept; this.salary = salary;
        }

        @Override
        public int compareTo(Employee other) {
            // natural order: ascending salary
            return Double.compare(this.salary, other.salary);
        }

        @Override
        public String toString() {
            return name + "(" + dept + "," + salary + ")";
        }
    }

    public static void main(String[] args) {

        List<Employee> employees = new ArrayList<>(Arrays.asList(
            new Employee("Alice",   "Engineering", 120000),
            new Employee("Bob",     "Engineering",  95000),
            new Employee("Charlie", "HR",          130000),
            new Employee("Diana",   "HR",           70000)
        ));

        // ── Point 1: Comparable — Collections.sort uses compareTo ────────────
        Collections.sort(employees);  // uses Employee.compareTo → sort by salary ASC
        System.out.println("Natural order (salary ASC): " + employees);

        // ── Point 2: Comparator — external, multiple strategies ──────────────
        // Sort by name
        Comparator<Employee> byName = Comparator.comparing(e -> e.name);
        employees.sort(byName);
        System.out.println("By name ASC:   " + employees);

        // Sort by name descending
        employees.sort(Comparator.comparing((Employee e) -> e.name).reversed());
        System.out.println("By name DESC:  " + employees);

        // ── Point 3: thenComparing — multi-level sort ────────────────────────
        // Sort by dept ASC, then salary DESC within same dept
        Comparator<Employee> multiSort = Comparator
            .comparing((Employee e) -> e.dept)
            .thenComparing(Comparator.comparingDouble((Employee e) -> e.salary).reversed());

        employees.sort(multiSort);
        System.out.println("By dept then salary DESC: " + employees);

        // ── Point 4: nullsFirst / nullsLast ──────────────────────────────────
        List<String> withNulls = new ArrayList<>(Arrays.asList("Banana", null, "Apple", null, "Cherry"));
        withNulls.sort(Comparator.nullsFirst(Comparator.naturalOrder()));
        System.out.println("nullsFirst: " + withNulls);

        withNulls.sort(Comparator.nullsLast(Comparator.naturalOrder()));
        System.out.println("nullsLast:  " + withNulls);

        // ── Point 5: When to use which ───────────────────────────────────────
        // Comparable: class has one obvious natural order (e.g., Integer, String, LocalDate)
        //             and you own/can modify the class
        // Comparator: need multiple sort orders, or sorting a class you DON'T own,
        //             or ad-hoc sorting in one place only
        System.out.println("\nRule: Comparable = class-level natural order");
        System.out.println("Rule: Comparator  = flexible external, multiple orderings");
    }
}
