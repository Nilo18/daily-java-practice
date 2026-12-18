package org.example.practice.warehouse;

import java.util.*;

public final class Inventory {
    private static Inventory instance;
    private final List<Product> inventory = new ArrayList<>();

    private Inventory() {
        List<Product> temp = List.of(
                new Product("Laptop", 5),
                new Product("Mouse", 12),
                new Product("Keyboard", 8),
                new Product("Monitor", 3)
        );

        inventory.addAll(temp);
    }

    public static Inventory getInstance() {
        if (instance == null) {
            instance = new Inventory();
        }

        return instance;
    }

    public List<Product> getInventory() {
        List<Product> copy = new ArrayList<>();

        for (Product product : inventory) {
            copy.add(new Product(product));
        }

        return copy;
    }

    public Map<String, Integer> getTotalQuantitiesSoldForEachProduct() {
        Map<String, Integer> totals = new HashMap<>();

        for (int i = 0; i < inventory.size() - 1; i++) {
            Product current = inventory.get(i);
            Product next = inventory.get(i + 1);

            if (current.getTotalSold() == next.getTotalSold()) {
                int compare = current.getName().compareTo(next.getName());

                if (compare <= 0) {
                    totals.put(current.getName(), current.getTotalSold());
                } else {
                    totals.put(next.getName(), next.getTotalSold());
                }
            }

            totals.put(current.getName(), current.getTotalSold());
        }

        if (!inventory.isEmpty()) {
            Product last = inventory.getLast();
            totals.put(last.getName(), last.getTotalSold());
        }

        List<Map.Entry<String, Integer>> entries = new ArrayList<>(totals.entrySet());

        entries.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
        return totals;
    }

    public Optional<Product> findByName(String name) {
        return inventory.stream()
                .filter(prod -> prod.getName().equals(name))
                .findFirst();
    }
}
