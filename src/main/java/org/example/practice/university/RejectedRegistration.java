package org.example.practice.university;

public record RejectedRegistration(
        Registration registration,
        String reason
) {}
