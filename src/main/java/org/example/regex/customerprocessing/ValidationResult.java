package org.example.regex.customerprocessing;

public record ValidationResult(
        boolean status,
        String failureReason
) {
}
