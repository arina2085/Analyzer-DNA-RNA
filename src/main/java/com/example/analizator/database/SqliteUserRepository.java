package com.example.analizator.database;

import com.example.analizator.model.UserProfile;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class SqliteUserRepository implements UserRepository {

    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.forLanguageTag("ru"));

    private final ObservableList<UserProfile> cache = FXCollections.observableArrayList();

    public SqliteUserRepository() {
        DatabaseManager.initializeSchema();
        reload();
    }

    private void reload() {
        String sql = "SELECT id, name, role, created_at FROM users ORDER BY id";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            cache.clear();
            while (rs.next()) {
                cache.add(new UserProfile(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("role"),
                        rs.getString("created_at")
                ));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка чтения профилей из SQLite", e);
        }
    }

    @Override
    public ObservableList<UserProfile> findAll() {
        return cache;
    }

    @Override
    public UserProfile findById(long id) {
        for (UserProfile p : cache) {
            if (p.id() == id) {
                return p;
            }
        }
        return null;
    }

    @Override
    public UserProfile create(String name, String role) {
        String cleanName = (name == null || name.isBlank()) ? "Без имени" : name.trim();
        String cleanRole = role == null ? "" : role.trim();
        String createdAt = LocalDate.now().format(DATE);

        String sql = "INSERT INTO users(name, role, created_at) VALUES(?,?,?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cleanName);
            ps.setString(2, cleanRole);
            ps.setString(3, createdAt);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                long id = keys.next() ? keys.getLong(1) : 0L;
                UserProfile created = new UserProfile(id, cleanName, cleanRole, createdAt);
                cache.add(created);
                return created;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка сохранения профиля в SQLite", e);
        }
    }
}