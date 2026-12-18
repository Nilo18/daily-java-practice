package org.example.practice.warehouse;

import java.util.*;

public class OrderService {
    private final Set<Order> acceptedOrders = new LinkedHashSet<>();
    private final Set<RejectedOrder> rejectedOrders = new LinkedHashSet<>();

    public void process(Order order) {
        String orderId = order.getId();
        boolean orderWasProcessed = false;

        for (Order o : acceptedOrders) {
            if (o.getId().equals(orderId)) {
                orderWasProcessed = true;
                break;
            }
        }

        for (RejectedOrder o : rejectedOrders) {
            if (o.getId().equals(orderId)) {
                orderWasProcessed = true;
                break;
            }
        }

        if (orderWasProcessed) {
            throw new IllegalArgumentException("This order was already processed");
        }

        List<Product> inventory = Inventory.getInstance().getInventory();

        for (Product product : order.getRequest()) {
            if (!inventory.contains(product)) {
                rejectedOrders.add(new RejectedOrder(order, "The given order contained products which were not in the inventory"));
                return;
            }

            if (product.getQuantity() <= 0) {
                rejectedOrders.add(new RejectedOrder(order, "The given order contained a product quantity whose quantity was not positive"));
                return;
            }

            Optional<Product> prod = Inventory.getInstance().findByName(product.getName());
            boolean isPresent = prod.isPresent();

            if (isPresent && product.getQuantity() > prod.get().getQuantity()) {
                rejectedOrders.add(new RejectedOrder(order, "The given order contained a product whose requested quantity exceeded the stock"));
                return;
            }

        }

        for (Product product : order.getRequest()) {
            Optional<Product> prod = Inventory.getInstance().findByName(product.getName());

            if (prod.isPresent()) {
                Product inventoryProduct = prod.get();

                inventoryProduct.decreaseStock(product.getQuantity());
                inventoryProduct.increaseTotalSold(product.getQuantity());
            }
        }

        acceptedOrders.add(order);
    }

    public List<String> getAcceptedOrderIds() {
        List<String> orderIds = new ArrayList<>();

        acceptedOrders.forEach(order -> orderIds.add(order.getId()));

        return orderIds;
    }

    public List<RejectedOrderDTO> getRejectedOrderIdsAndReasons() {
        List<RejectedOrderDTO> rejected = new ArrayList<>();

        rejectedOrders.forEach(order -> rejected.add(new RejectedOrderDTO(order.getId(), order.getReason())));

        return rejected;
    }
}
