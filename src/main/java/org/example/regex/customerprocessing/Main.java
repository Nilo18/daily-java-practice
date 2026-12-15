package org.example.regex.customerprocessing;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        Path path = Path.of("customers.txt");
        String content = Files.readString(path);
        List<Customer> customers = DataExtractor.extract(content);
        Reporter reporter = new Reporter();

        for (Customer customer : customers) {
            ValidationResult result = Validator.validateCustomer(customer);
            String maskedPhone = Transformer.maskPhoneNumber(customer.getPhone());
            customer.setPhone(maskedPhone);

            if (result.status()) {
                reporter.addToApproved(customer);
            } else {
                reporter.addToRejected(new RejectedCustomer(customer.getFullName(), customer.getEmail(), customer.getPhone(), result.failureReason()));
            }
        }

        reporter.printResult();
    }
}
