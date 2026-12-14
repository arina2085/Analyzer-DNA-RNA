package com.example.analizator.database;

import com.example.analizator.model.UserProfile;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.time.LocalDateTime;

public class InMemoryUserRepository implements UserRepository {

    private long nextId = 3L;

    private final ObservableList<UserProfile> users = FXCollections.observableArrayList(
            new UserProfile(1L, "Исследователь", "Лаборант", "2026-12-01"),
            new UserProfile(2L, "Студент", "Практикант", "2026-12-01")
    );

    @Override
    public ObservableList<UserProfile> findAll() {
        return users;
    }

    @Override
    public UserProfile findById(long id) {
        return users.stream()
                .filter(u -> u.id() == id)
                .findFirst()
                .orElse(null);
    }

    @Override
    public UserProfile create(String name, String role) {
        String cleanName = (name == null || name.isBlank())
                ? "Пользователь #" + nextId
                : name.trim();
        String cleanRole = (role == null || role.isBlank()) ? "Исследователь" : role.trim();

        UserProfile created = new UserProfile(
                nextId++,
                cleanName,
                cleanRole,
                LocalDateTime.now().toString()
        );
        users.add(created);
        return created;
    }
}