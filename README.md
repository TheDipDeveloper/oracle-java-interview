# ☕ Oracle Java Interview Questions — 3 to 6 Years Experience

> **YouTube Channel:** [{Dip Developer}](https://youtube.com/@DipDeveloper)  
> **Video:** Oracle Java Interview Experience | Core Java | 3–6 Years

---

## 📋 How to Use This Repo

1. Clone or download this repo
2. Open in **IntelliJ IDEA** (File → Open → select root folder)
3. Set SDK to **JDK 25** (File → Project Structure → SDK)
4. Each `.java` file = one interview question
5. Read the `INTERVIEW QUESTION` at the top → explain it in your own words → run the code to see output
6. The comments guide you on **key points to cover** in your actual interview

---

## 📌 Questions Index

| # | File | Topic | Difficulty |
|---|------|--------|------------|
| 01 | `Q01_StringImmutabilityAndPool.java` | String Immutability, String Pool, intern() | ⭐⭐ |
| 02 | `Q02_HashMapInternals.java` | HashMap internals, hashCode + equals contract | ⭐⭐⭐ |
| 03 | `Q03_Java8StreamsAPI.java` | Streams API — filter, map, reduce, flatMap | ⭐⭐⭐ |
| 04 | `Q04_FunctionalInterfaces.java` | Functional Interfaces, Lambda, Method References | ⭐⭐⭐ |
| 05 | `Q05_OptionalClass.java` | Optional — orElse vs orElseGet, map, flatMap | ⭐⭐ |
| 06 | `Q06_ComparableVsComparator.java` | Comparable vs Comparator, Java 8 Comparator API | ⭐⭐ |
| 07 | `Q07_ConcurrentCollections.java` | ConcurrentHashMap vs HashMap vs Hashtable | ⭐⭐⭐ |
| 08 | `Q08_VolatileAndSynchronized.java` | volatile, synchronized, AtomicInteger | ⭐⭐⭐⭐ |
| 09 | `Q09_ExceptionHandling.java` | Checked vs Unchecked, try-with-resources, multi-catch | ⭐⭐ |
| 10 | `Q10_GenericsAndWildcards.java` | Generics, wildcards, PECS rule, type erasure | ⭐⭐⭐⭐ |
| 11 | `Q11_DefaultAndStaticMethods.java` | Default & Static methods in interfaces, diamond problem | ⭐⭐⭐ |
| 12 | `Q12_AdvancedCollectors.java` | groupingBy, partitioningBy, joining, toMap | ⭐⭐⭐ |
| 13 | `Q13_CompletableFuture.java` | CompletableFuture, thenApply, thenCombine, allOf | ⭐⭐⭐⭐ |
| 14 | `Q14_JavaMemoryModel.java` | Stack vs Heap, GC, WeakReference, memory leaks | ⭐⭐⭐⭐ |
| 15 | `Q15_DesignPatterns.java` | Singleton, Builder, Strategy, Observer patterns | ⭐⭐⭐ |

---

## 🗂️ Repository Structure

```
oracle-java-interview/
└── src/
    └── com/
        └── dipdeveloper/
            └── oracle/
                ├── Q01_StringImmutabilityAndPool.java
                ├── Q02_HashMapInternals.java
                ├── Q03_Java8StreamsAPI.java
                ├── Q04_FunctionalInterfaces.java
                ├── Q05_OptionalClass.java
                ├── Q06_ComparableVsComparator.java
                ├── Q07_ConcurrentCollections.java
                ├── Q08_VolatileAndSynchronized.java
                ├── Q09_ExceptionHandling.java
                ├── Q10_GenericsAndWildcards.java
                ├── Q11_DefaultAndStaticMethods.java
                ├── Q12_AdvancedCollectors.java
                ├── Q13_CompletableFuture.java
                ├── Q14_JavaMemoryModel.java
                └── Q15_DesignPatterns.java
```

---

## ❓ Questions Covered (Quick Reference)

### Q01 — String Immutability & String Pool
**Q:** Why is String immutable? What is the String Pool?  
**Must Know:** `==` vs `.equals()`, `intern()`, `new String()` bypasses pool, why immutability matters (thread-safety, hashcode caching)

---

### Q02 — HashMap Internals
**Q:** How does HashMap work internally? What is a hash collision?  
**Must Know:** bucket array, `hashCode() + equals()` contract, LinkedList → TreeNode (Java 8), load factor 0.75, resize mechanism

---

### Q03 — Java 8 Streams API
**Q:** What is lazy evaluation in Streams? Intermediate vs terminal operations?  
**Must Know:** `filter → map → collect` pipeline, `reduce`, `flatMap`, `findFirst` vs `findAny`, stream can only be consumed once, `parallelStream`

---

### Q04 — Functional Interfaces & Lambdas
**Q:** What is a Functional Interface? Name built-in ones?  
**Must Know:** `@FunctionalInterface`, `Predicate`, `Function`, `Consumer`, `Supplier`, `BiFunction`, 4 types of method references, `andThen`, `compose`

---

### Q05 — Optional
**Q:** What is Optional? `orElse` vs `orElseGet`?  
**Must Know:** `of` vs `ofNullable`, `orElseGet` is lazy (use when default is expensive), `map`, `flatMap`, `orElseThrow`, never use as parameter/field

---

### Q06 — Comparable vs Comparator
**Q:** When to use Comparable vs Comparator?  
**Must Know:** Comparable = natural order inside class, Comparator = external/multiple orderings, `thenComparing`, `reversed`, `nullsFirst`

---

### Q07 — Concurrent Collections
**Q:** ConcurrentHashMap vs HashMap vs Hashtable?  
**Must Know:** HashMap not thread-safe, Hashtable legacy (avoid), ConcurrentHashMap bucket-level lock + CAS reads, `merge`, `computeIfAbsent`, no null keys in CHM

---

### Q08 — volatile & synchronized
**Q:** What is `volatile`? How is it different from `synchronized`?  
**Must Know:** volatile = visibility only (not atomicity), `i++` is not atomic, synchronized = visibility + atomicity, `AtomicInteger` CAS, double-checked locking requires `volatile`

---

### Q09 — Exception Handling
**Q:** Checked vs unchecked exceptions? What is try-with-resources?  
**Must Know:** Throwable hierarchy, checked = compile-time enforcement, RuntimeException = unchecked, `AutoCloseable`, multi-catch, finally always runs, exception chaining

---

### Q10 — Generics & Wildcards
**Q:** `? extends T` vs `? super T`? What is type erasure?  
**Must Know:** PECS rule (Producer Extends, Consumer Super), type erasure = compile-time only, `<T extends Comparable<T>>` bounded type param

---

### Q11 — Default & Static Interface Methods
**Q:** Why were default methods added? What is the diamond problem?  
**Must Know:** backward compatibility (Collection.forEach), diamond problem = must override when two interfaces have same default, `InterfaceName.super.method()`

---

### Q12 — Advanced Collectors
**Q:** Explain groupingBy, partitioningBy with downstream collectors  
**Must Know:** `groupingBy` + `counting/averagingDouble/mapping`, `partitioningBy` = 2 groups, `joining`, `summarizingDouble`, `toMap`, `collectingAndThen`

---

### Q13 — CompletableFuture
**Q:** How is CompletableFuture better than Future?  
**Must Know:** Future.get() blocks, CF is non-blocking + composable, `supplyAsync`, `thenApply`, `thenCombine` (parallel), `thenCompose` (sequential), `exceptionally`, `allOf`, `anyOf`

---

### Q14 — Java Memory Model
**Q:** Stack vs Heap? How does GC work? What causes memory leaks?  
**Must Know:** Stack = per-thread, primitives + refs; Heap = objects; Young/Old Gen; Minor vs Full GC; WeakHashMap; common leak = unbounded static collection; `-Xmx`, `-Xms` flags

---

### Q15 — Design Patterns
**Q:** Explain Singleton, Builder, Strategy, Observer patterns  
**Must Know:** Enum Singleton (best), Builder = readable immutable object construction, Strategy = runtime algorithm swap (lambdas replace classes), Observer = pub/sub decoupling

---

## 🛠️ Running the Code

### Option 1: IntelliJ IDEA
1. Right-click any `.java` file → Run
2. Output appears in the Run console

### Option 2: Command line
```bash
cd oracle-java-interview
javac -d out src/com/dipdeveloper/oracle/Q01_StringImmutabilityAndPool.java
java -cp out com.dipdeveloper.oracle.Q01_StringImmutabilityAndPool
```

### Option 3: Run all
```bash
javac -d out src/com/dipdeveloper/oracle/*.java
for class in Q01 Q02 Q03 Q04 Q05 Q06 Q07 Q08 Q09 Q10 Q11 Q12 Q13 Q14 Q15; do
  java -cp out com.dipdeveloper.oracle.${class}_*
done
```

---

## 🔔 Connect & Support

- **YouTube:** Subscribe to [{Dip Developer}](https://youtube.com/@DipDeveloper) for more Java & Spring Boot content
- **GitHub:** Star ⭐ this repo if it helped you
- **Comment:** Drop the question number that was trickiest for you 👇

---

> 📝 **Note:** Code uses Java 8 features (Streams, Lambdas, Optional) and `record` types (Java 16+).  
> Tested on JDK 25. Run with `java --enable-preview` if any preview feature warnings appear.
