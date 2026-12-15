package org.example.regex.customerprocessing;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DataExtractor {
    public static List<Customer> extract(String input) {
        Pattern pattern = Pattern.compile("NAME: (\\w+, \\w+); EMAIL: (\\w+@\\w+\\.\\w+|\\w+@\\w+); PHONE: (\\d{3}-\\d{3}-\\d{4}|\\d+)");

        Matcher matcher = pattern.matcher(input);

        List<Customer> customers = new ArrayList<>();
        while (matcher.find()) {
            customers.add(
                    new Customer(
                            Transformer.normalizeName(matcher.group(1)),
                            matcher.group(2),
                            matcher.group(3)
                    )
            );
        }

        return customers;
    }
}
