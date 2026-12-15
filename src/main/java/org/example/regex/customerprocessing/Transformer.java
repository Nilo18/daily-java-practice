package org.example.regex.customerprocessing;

public class Transformer {
    public static String normalizeName(String name) {
        return name.replaceAll("(\\w+), (\\w+)", "$2 $1");
    }

    public static String maskPhoneNumber(String phoneNumber) {
        return phoneNumber.replaceAll("(\\d{3})-(\\d{3})-(\\d{4})", "***-***-$3");
    }
}
