package org.example.practice.warehouse;

import java.util.List;

public class RejectedOrder extends Order {
    private final String reason;

    public RejectedOrder(List<Product> request, String reason) {
        super(request);
        this.reason = reason;
    }

    public RejectedOrder(Order order, String reason) {
        super(order);
        this.reason = reason;
    }

    public String getReason() {
        return reason;
    }
}
