package org.example.practice.warehouse;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Order {
    private final String id;
    private final List<Product> request;

    public Order(List<Product> request) {
        this.id = UUID.randomUUID().toString();
        this.request = defensiveCopy(request);
    }

    public Order(Order order) {
        this.id = order.getId();
        this.request = defensiveCopy(order.getRequest());
    }

    private List<Product> defensiveCopy(List<Product> from) {
        List<Product> copy = new ArrayList<>();

        for (Product item : from) {
            copy.add(new Product(item));
        }

        return copy;
    }

    public String getId() {
        return id;
    }

    public List<Product> getRequest() {
        return defensiveCopy(request);
    }
}
