package com.example.analizator.model;

public record UserProfile(
        long id,
        String name,
        String role,
        String createdAt
) {
    @Override
    public String toString() {
        return (role == null || role.isBlank()) ? name : name + " (" + role + ")";
    }
}
