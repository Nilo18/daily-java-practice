package org.example.regex.customerprocessing;

public class Validator {
    public static boolean validateName(String name) {
        return name.matches("[A-Z a-z]+");
    }

    public static boolean validateEmail(String email) {
        return email.matches("\\w+@[A-Za-z0-9-]+\\.[A-Za-z]{2,}");
    }

    public static boolean validatePhone(String phone) {
        return phone.matches("\\d{3}-\\d{3}-\\d{4}");
    }

    public static ValidationResult validateCustomer(Customer customer) {
        boolean nameIsValid = validateName(customer.getFullName());
        boolean emailIsValid = validateEmail(customer.getEmail());
        boolean phoneIsValid = validatePhone(customer.getPhone());

        String failureReason = "";

        if (!nameIsValid) {
            failureReason = "Invalid name";
        }

        if (!emailIsValid) {
            failureReason = "Invalid email";
        }

        if (!phoneIsValid) {
            failureReason = "Invalid phone number";
        }

        return new ValidationResult(validateName(customer.getFullName())
                && validateEmail(customer.getEmail()) && validatePhone(customer.getPhone()), failureReason);
    }
}
