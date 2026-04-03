package com.dipdeveloper.oracle;

/**
 * ============================================================
 * Q11 — Default & Static Methods in Interfaces (Java 8)
 * ============================================================
 * INTERVIEW QUESTION:
 *   "What are default methods in interfaces? Why were they introduced?
 *    What is the diamond problem and how does Java resolve it?"
 *
 * KEY POINTS TO COVER:
 *  1. Default method — has a body in interface (keyword: default)
 *     Introduced to add new methods to existing interfaces WITHOUT breaking implementors
 *     (e.g., Collection.forEach, List.sort, Iterable.spliterator added in Java 8)
 *  2. Static method in interface — utility method, belongs to interface not instance
 *  3. Diamond problem — class implements two interfaces with same default method
 *     Resolution: class MUST override, or explicitly call InterfaceName.super.method()
 *  4. Abstract class vs interface: use interface for pure API + default utility methods
 *     use abstract class when you need state/constructors/private fields
 * ============================================================
 */
public class Q11_DefaultAndStaticMethods {

    // ── Interface with default and static methods ─────────────────────────────
    interface Greetable {
        String getName();  // abstract — must implement

        default String greet() {
            return "Hello, " + getName() + "!";  // default — can override or inherit
        }

        default String greetFormal() {
            return "Good day, " + getName() + ".";
        }

        static String channelName() {
            return "Dip Developer";  // static — call as Greetable.channelName()
        }
    }

    interface Farewell {
        String getName();

        default String greet() {  // same signature as Greetable.greet() → DIAMOND PROBLEM
            return "Goodbye, " + getName() + "!";
        }
    }

    // ── Class implementing one interface — inherits default ───────────────────
    static class User implements Greetable {
        private final String name;
        User(String name) { this.name = name; }

        @Override public String getName() { return name; }
        // greet() inherited from Greetable — no need to override
        // Can override if needed: @Override public String greet() { return "Hey, " + name; }
    }

    // ── Diamond problem resolution — must override ─────────────────────────────
    static class Contact implements Greetable, Farewell {
        private final String name;
        Contact(String name) { this.name = name; }

        @Override public String getName() { return name; }

        @Override
        public String greet() {
            // Ambiguous — must override explicitly
            // Option 1: Pick one
            return Greetable.super.greet();  // explicitly call Greetable's default
            // Option 2: combine both:
            // return Greetable.super.greet() + " | " + Farewell.super.greet();
        }
    }

    // ── Abstract class: use when you need shared state ────────────────────────
    static abstract class Animal {
        private String name;  // state — not possible in interface

        Animal(String name) { this.name = name; }  // constructor — not in interface

        String getName() { return name; }

        abstract String speak();  // subclasses must implement

        String describe() { return getName() + " says: " + speak(); } // concrete
    }

    static class Dog extends Animal {
        Dog(String name) { super(name); }
        @Override String speak() { return "Woof!"; }
    }

    public static void main(String[] args) {

        // ── Default method inherited ──────────────────────────────────────────
        User user = new User("Alice");
        System.out.println(user.greet());        // Hello, Alice!
        System.out.println(user.greetFormal());  // Good day, Alice.

        // ── Static interface method ────────────────────────────────────────────
        System.out.println(Greetable.channelName());  // Dip Developer
        // user.channelName();  // ← compile error — static method on interface, call via type

        // ── Diamond problem resolved ──────────────────────────────────────────
        Contact c = new Contact("Bob");
        System.out.println(c.greet());  // Hello, Bob! (Greetable.super.greet() chosen)

        // ── Abstract class usage ──────────────────────────────────────────────
        Animal dog = new Dog("Rex");
        System.out.println(dog.describe());  // Rex says: Woof!

        // ── Key rule ──────────────────────────────────────────────────────────
        System.out.println("\nRule: Class > Interface (class impl always wins over default)");
        System.out.println("Rule: Subinterface default wins over parent interface default");
        System.out.println("Rule: Two equal-level defaults → must override explicitly");
    }
}
