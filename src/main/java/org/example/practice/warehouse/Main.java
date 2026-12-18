package org.example.practice.warehouse;

import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        Inventory inventory = Inventory.getInstance();
        OrderService service = new OrderService();

        System.out.println("========== INITIAL INVENTORY ==========");
        inventory.getInventory().forEach(System.out::println);

        Order order1 = new Order(List.of(
                new Product("Laptop", 2),
                new Product("Mouse", 4)
        ));

        Order order2 = new Order(List.of(
                new Product("Keyboard", 3),
                new Product("Monitor", 1),
                new Product("Mouse", 2)
        ));

        Order order3 = new Order(List.of(
                new Product("Headphones", 2)
        ));

        Order order4 = new Order(List.of(
                new Product("Laptop", -2)
        ));

        Order order5 = new Order(List.of(
                new Product("Keyboard", 0)
        ));

        Order order6 = new Order(List.of(
                new Product("Monitor", 100)
        ));

        Order order7 = new Order(List.of(
                new Product("Mouse", 1),
                new Product("Printer", 2)
        ));

        Order order8 = new Order(List.of(
                new Product("Keyboard", 2),
                new Product("Laptop", 50)
        ));

        Order order9 = new Order(List.of(
                new Product("Laptop", 3)
        ));

        Order order10 = new Order(List.of(
                new Product("Laptop", 1)
        ));

        Order order11 = new Order(List.of(
                new Product("Mouse", 2),
                new Product("Mouse", 3)
        ));

        Order order12 = new Order(List.of());

        List<Order> orders = List.of(
                order1, order2, order3, order4,
                order5, order6, order7, order8,
                order9, order10, order11, order12
        );

        System.out.println("\n========== PROCESSING ORDERS ==========");

        for (int i = 0; i < orders.size(); i++) {
            Order order = orders.get(i);

            System.out.println("\nOrder #" + (i + 1));
            System.out.println("ID: " + order.getId());
            System.out.println("Request: " + order.getRequest());

            try {
                service.process(order);

                if (service.getAcceptedOrderIds().contains(order.getId())) {
                    System.out.println("Status: ACCEPTED");
                } else {
                    System.out.println("Status: REJECTED");

                    service.getRejectedOrderIdsAndReasons().stream()
                            .filter(dto -> dto.id().equals(order.getId()))
                            .forEach(dto ->
                                    System.out.println("Reason: " + dto.reason()));
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Exception: " + e.getMessage());
            }

            System.out.println("Inventory: " + inventory.getInventory());
        }

        System.out.println("\n========== DUPLICATE ORDERS ==========");

        try {
            service.process(order1);
        } catch (IllegalArgumentException e) {
            System.out.println("Duplicate order #1: " + e.getMessage());
        }

        try {
            service.process(order3);
        } catch (IllegalArgumentException e) {
            System.out.println("Duplicate order #3: " + e.getMessage());
        }

        try {
            service.process(new Order(order1));
        } catch (IllegalArgumentException e) {
            System.out.println("Copied order #1: " + e.getMessage());
        }

        System.out.println("\n========== ACCEPTED ORDERS ==========");
        service.getAcceptedOrderIds().forEach(System.out::println);

        System.out.println("\n========== REJECTED ORDERS ==========");
        service.getRejectedOrderIdsAndReasons().forEach(dto ->
                System.out.println(dto.id() + " -> " + dto.reason())
        );

        System.out.println("\n========== TOTAL QUANTITIES SOLD ==========");
        inventory.getTotalQuantitiesSoldForEachProduct().forEach((name, quantity) ->
                System.out.println(name + " -> " + quantity)
        );

        System.out.println("\n========== FINAL INVENTORY ==========");
        inventory.getInventory().forEach(product ->
                System.out.printf(
                        "%-12s | Stock: %-3d | Total sold: %d%n",
                        product.getName(),
                        product.getQuantity(),
                        product.getTotalSold()
                )
        );

        System.out.println("\n========== SUMMARY ==========");
        System.out.println("Total orders: " + orders.size());
        System.out.println("Accepted: " + service.getAcceptedOrderIds().size());
        System.out.println("Rejected: " + service.getRejectedOrderIdsAndReasons().size());

        System.out.println("\n========== DEFENSIVE COPY TEST ==========");

        List<Product> products = new ArrayList<>(List.of(
                new Product("Mouse", 2)
        ));

        Order testOrder = new Order(products);

        System.out.println("Original request: " + testOrder.getRequest());

        products.get(0).setStock(999);
        products.add(new Product("Tablet", 10));

        System.out.println("After changing original list: " + testOrder.getRequest());

        testOrder.getRequest().get(0).setStock(500);
        testOrder.getRequest().clear();

        System.out.println("After changing returned list: " + testOrder.getRequest());

        System.out.println("\n========== INVENTORY COPY TEST ==========");

        List<Product> inventoryCopy = inventory.getInventory();

        inventoryCopy.get(0).setStock(999);
        inventoryCopy.clear();

        System.out.println("Original inventory: " + inventory.getInventory());

        System.out.println("\n========== SINGLETON TEST ==========");
        System.out.println(inventory == Inventory.getInstance());
    }
}