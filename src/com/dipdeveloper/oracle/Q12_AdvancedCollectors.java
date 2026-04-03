package com.dipdeveloper.oracle;

import java.util.*;
import java.util.stream.*;

/**
 * ============================================================
 * Q12 — Advanced Collectors (groupingBy, partitioningBy, etc.)
 * ============================================================
 * INTERVIEW QUESTION:
 *   "What are some advanced uses of Collectors? Explain groupingBy,
 *    partitioningBy, and downstream collectors with examples."
 *
 * KEY POINTS TO COVER:
 *  1. Collectors.groupingBy    → group by a key → Map<K, List<T>>
 *  2. Collectors.partitioningBy → split into true/false → Map<Boolean, List<T>>
 *  3. Downstream collectors    → counting, summingInt, averagingDouble, joining, mapping
 *  4. Collectors.toUnmodifiableList (Java 10) vs toList() (Java 16)
 *  5. Custom collector — implement Collector interface
 * ============================================================
 */
public class Q12_AdvancedCollectors {

    record Product(String name, String category, double price, int stock) {}

    public static void main(String[] args) {

        List<Product> products = List.of(
            new Product("Laptop",    "Electronics", 75000, 10),
            new Product("Phone",     "Electronics", 45000, 25),
            new Product("T-Shirt",   "Clothing",     1200,  100),
            new Product("Jeans",     "Clothing",     2500,  80),
            new Product("Headphones","Electronics", 12000,  50),
            new Product("Jacket",    "Clothing",     5500,  40)
        );

        // ── 1. groupingBy — basic (category → list of products) ─────────────
        Map<String, List<Product>> byCategory = products.stream()
            .collect(Collectors.groupingBy(Product::category));
        System.out.println("Categories: " + byCategory.keySet());

        // ── 2. groupingBy + downstream: count per category ───────────────────
        Map<String, Long> countByCategory = products.stream()
            .collect(Collectors.groupingBy(Product::category, Collectors.counting()));
        System.out.println("Count by category: " + countByCategory);

        // ── 3. groupingBy + downstream: average price per category ───────────
        Map<String, Double> avgPriceByCategory = products.stream()
            .collect(Collectors.groupingBy(
                Product::category,
                Collectors.averagingDouble(Product::price)
            ));
        avgPriceByCategory.forEach((cat, avg) ->
            System.out.printf("Avg price %-12s : %.0f%n", cat, avg));

        // ── 4. groupingBy + downstream: names per category (mapping) ─────────
        Map<String, List<String>> namesByCategory = products.stream()
            .collect(Collectors.groupingBy(
                Product::category,
                Collectors.mapping(Product::name, Collectors.toList())
            ));
        System.out.println("Names by category: " + namesByCategory);

        // ── 5. partitioningBy — two groups: true / false ─────────────────────
        Map<Boolean, List<Product>> partitioned = products.stream()
            .collect(Collectors.partitioningBy(p -> p.price() > 10000));
        System.out.println("Expensive (>10k): " + partitioned.get(true).stream().map(Product::name).toList());
        System.out.println("Affordable:       " + partitioned.get(false).stream().map(Product::name).toList());

        // ── 6. Collectors.joining — concatenate strings ───────────────────────
        String csvNames = products.stream()
            .map(Product::name)
            .collect(Collectors.joining(", ", "[", "]"));  // delimiter, prefix, suffix
        System.out.println("CSV names: " + csvNames);

        // ── 7. summarizingDouble — get stats in one pass ──────────────────────
        DoubleSummaryStatistics priceStats = products.stream()
            .collect(Collectors.summarizingDouble(Product::price));
        System.out.printf("Price stats → min=%.0f max=%.0f avg=%.0f count=%d%n",
            priceStats.getMin(), priceStats.getMax(), priceStats.getAverage(), priceStats.getCount());

        // ── 8. toMap — convert to map with key/value extractors ───────────────
        Map<String, Double> nameToPriceMap = products.stream()
            .collect(Collectors.toMap(
                Product::name,
                Product::price,
                (existing, replacement) -> existing  // merge fn for duplicate keys
            ));
        System.out.println("Laptop price: " + nameToPriceMap.get("Laptop"));

        // ── 9. collectingAndThen — post-process collector result ─────────────
        // Get top 3 most expensive products (unmodifiable)
        List<Product> top3 = products.stream()
            .sorted(Comparator.comparingDouble(Product::price).reversed())
            .limit(3)
            .collect(Collectors.collectingAndThen(
                Collectors.toList(),
                Collections::unmodifiableList  // post-process: wrap as unmodifiable
            ));
        System.out.println("Top 3 expensive: " + top3.stream().map(Product::name).toList());
    }
}
