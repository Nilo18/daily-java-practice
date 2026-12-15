package org.example.regex.customerprocessing;

import java.util.ArrayList;
import java.util.List;

public class Reporter {
    private final List<Customer> approved = new ArrayList<>();
    private final List<RejectedCustomer> rejected = new ArrayList<>();

    public void addToApproved(Customer customer) {
        approved.add(customer);
    }

    public void addToRejected(RejectedCustomer customer) {
        rejected.add(customer);
    }

    public void printResult() {
        System.out.println("=== Successfully processed customers ===");
        System.out.println();
        approved.forEach(approved -> {
            IO.println(approved.getFullName() + " | " + approved.getEmail() + " | " + approved.getPhone());
        });
        System.out.println();
        System.out.println("=== Rejected records ===");
        System.out.println();
        rejected.forEach(rejected -> {
            IO.println(rejected.getFullName() + ": " + rejected.getRejectionReason());
        });
        System.out.println();
        System.out.println("=== Summary ===");
        System.out.println();
        int total = approved.size() + rejected.size();
        System.out.println("Total records: " + total);
        System.out.println("Successful: " + approved.size());
        System.out.println("Rejected: " + rejected.size());
    }

    public List<Customer> getApproved() {
        // Avoid exposing the internal state through the getter by copying
        // I know that this creates a shallow copy, but in this case it is safe because
        // Customer only contains String fields which are immutable
        return List.copyOf(approved);
    }

    public List<Customer> getRejected() {
        return List.copyOf(rejected);
    }
}
