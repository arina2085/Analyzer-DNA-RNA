package com.example.analizator.database;

import com.example.analizator.model.HistoryEntry;
import com.example.analizator.model.RecentAnalysisItem;
import com.example.analizator.model.ReferenceSequenceEntry;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SqliteSequenceDataRepository {

    private static final DateTimeFormatter SHORT_DATE =
            DateTimeFormatter.ofPattern("dd.MM", Locale.forLanguageTag("ru"));

    public SqliteSequenceDataRepository() {
        DatabaseManager.initializeSchema();
    }

    public List<HistoryEntry> getHistoryByUser(long userId) {
        String sql = """
                SELECT id, created_label, title, seq_type, seq_length, gc_percent, sequence
                FROM history_entries WHERE user_id = ? ORDER BY id DESC
                """;
        List<HistoryEntry> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new HistoryEntry(
                            rs.getLong("id"),
                            rs.getString("created_label"),
                            rs.getString("title"),
                            rs.getString("seq_type"),
                            rs.getInt("seq_length"),
                            rs.getDouble("gc_percent"),
                            rs.getString("sequence")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка загрузки истории из SQLite", e);
        }
        return list;
    }

    public HistoryEntry addHistoryEntry(long userId, String title, String type,
                                        int length, double gcPercent, String sequence) {
        String label = LocalDate.now().format(SHORT_DATE);
        String sql = """
                INSERT INTO history_entries(user_id, created_label, title, seq_type, seq_length, gc_percent, sequence)
                VALUES(?,?,?,?,?,?,?)
                """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, userId);
            ps.setString(2, label);
            ps.setString(3, title);
            ps.setString(4, type);
            ps.setInt(5, length);
            ps.setDouble(6, gcPercent);
            ps.setString(7, sequence);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                long id = keys.next() ? keys.getLong(1) : 0L;
                return new HistoryEntry(id, label, title, type, length, gcPercent, sequence);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка сохранения записи истории в SQLite", e);
        }
    }

    public void deleteHistoryEntry(long id) {
        String sql = "DELETE FROM history_entries WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка удаления записи истории из SQLite", e);
        }
    }

    public List<RecentAnalysisItem> getRecentAnalyses(long userId, int limit) {
        String sql = """
                SELECT id, title, seq_length FROM recent_analyses
                WHERE user_id = ? ORDER BY id DESC LIMIT ?
                """;
        List<RecentAnalysisItem> items = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(new RecentAnalysisItem(
                            rs.getLong("id"),
                            rs.getString("title"),
                            rs.getInt("seq_length")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка загрузки недавних анализов из SQLite", e);
        }
        return items;
    }

    public RecentAnalysisItem addRecentAnalysis(long userId, String title, int length) {
        String sql = "INSERT INTO recent_analyses(user_id, title, seq_length, created_at) VALUES(?,?,?,?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, userId);
            ps.setString(2, title);
            ps.setInt(3, length);
            ps.setLong(4, System.currentTimeMillis());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                long id = keys.next() ? keys.getLong(1) : 0L;
                return new RecentAnalysisItem(id, title, length);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка сохранения недавнего анализа в SQLite", e);
        }
    }

    public void trimRecentAnalyses(long userId, int keep) {
        String sql = """
                DELETE FROM recent_analyses
                WHERE user_id = ? AND id NOT IN (
                    SELECT id FROM recent_analyses WHERE user_id = ? ORDER BY id DESC LIMIT ?
                )
                """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, userId);
            ps.setInt(3, keep);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка очистки недавних анализов в SQLite", e);
        }
    }

    public List<ReferenceSequenceEntry> getAllReferenceEntries() {
        String sql = """
                SELECT id, title, seq_type, sequence, organism_name, organism_group, biological_role
                FROM reference_sequences ORDER BY id DESC
                """;
        List<ReferenceSequenceEntry> entries = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                entries.add(new ReferenceSequenceEntry(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getString("seq_type"),
                        rs.getString("sequence"),
                        rs.getString("organism_name"),
                        rs.getString("organism_group"),
                        rs.getString("biological_role")
                ));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка чтения справочника эталонов из SQLite", e);
        }
        return entries;
    }

    public ReferenceSequenceEntry addReferenceEntry(String title, String seqType, String sequence,
                                                    String organismName, String organismGroup,
                                                    String biologicalRole) {
        String sql = """
                INSERT INTO reference_sequences(title, seq_type, sequence, organism_name, organism_group, biological_role)
                VALUES(?,?,?,?,?,?)
                """;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, title);
            ps.setString(2, seqType);
            ps.setString(3, sequence);
            ps.setString(4, organismName);
            ps.setString(5, organismGroup);
            ps.setString(6, biologicalRole);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                long id = keys.next() ? keys.getLong(1) : 0L;
                return new ReferenceSequenceEntry(id, title, seqType, sequence, organismName, organismGroup, biologicalRole);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка добавления эталона в SQLite", e);
        }
    }
}