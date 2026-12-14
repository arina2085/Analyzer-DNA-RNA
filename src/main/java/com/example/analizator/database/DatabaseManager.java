package com.example.analizator.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:analizator.db";

    private DatabaseManager() {}

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    public static void initializeSchema() {
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            st.execute("""
                    CREATE TABLE IF NOT EXISTS users(
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL,
                        role TEXT NOT NULL,
                        created_at TEXT NOT NULL
                    )""");
            st.execute("""
                    CREATE TABLE IF NOT EXISTS history_entries(
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        user_id INTEGER NOT NULL,
                        created_label TEXT NOT NULL,
                        title TEXT NOT NULL,
                        seq_type TEXT NOT NULL,
                        seq_length INTEGER NOT NULL,
                        gc_percent REAL NOT NULL,
                        sequence TEXT NOT NULL,
                        FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE
                    )""");
            st.execute("""
                    CREATE TABLE IF NOT EXISTS recent_analyses(
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        user_id INTEGER NOT NULL,
                        title TEXT NOT NULL,
                        seq_length INTEGER NOT NULL,
                        created_at INTEGER NOT NULL,
                        FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE
                    )""");
            st.execute("""
                    CREATE TABLE IF NOT EXISTS reference_sequences(
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        title TEXT NOT NULL,
                        seq_type TEXT NOT NULL,
                        sequence TEXT NOT NULL,
                        organism_name TEXT NOT NULL,
                        organism_group TEXT NOT NULL,
                        biological_role TEXT NOT NULL
                    )""");

            int version;
            try (ResultSet rs = st.executeQuery("PRAGMA user_version")) {
                version = rs.next() ? rs.getInt(1) : 0;
            }
            if (version < 1) {
                seedFirstRunData(st);
                st.execute("PRAGMA user_version = 1");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка инициализации SQLite: " + e.getMessage(), e);
        }
    }

    /** Демо-данные только для самого первого запуска (пустая БД).
     *  Вставляем от старых к новым, чтобы ORDER BY id DESC показывал свежие сверху. */
    private static void seedFirstRunData(Statement st) throws SQLException {
        st.executeUpdate("""
                INSERT INTO users(name, role, created_at) VALUES
                ('Исследователь', 'Биоинформатик', '20.11.2026'),
                ('Студент', 'Учебный профиль', '20.11.2026')
                """);

        st.executeUpdate("""
                INSERT INTO history_entries(user_id, created_label, title, seq_type, seq_length, gc_percent, sequence) VALUES
                (1, '18.11', 'TATA_PANEL', 'DNA', 200, 41.0,
                 'ATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGCATATATATGCGC'),
                (1, '19.11', 'LAC_RNA', 'RNA', 85, 52.0,
                 'AUGGCUAAGCUGACCUGAAUUCGAUGCAUAAUGGCUAAGCUGACCUGAAUUCGAUGCAUAAUGGCUAAGCUGACCUGAAUU'),
                (1, '20.11', 'HBB_SAMPLE', 'DNA', 120, 48.0,
                 'ATGCGTACGTAGCTAGCTAGCTAGCATGCATGCTAGCTAGCATGCGTACGTAGCTAGCTAGCTAGCATGCATGCTAGCTAGCATGCGTACGTAGCTAGCTAGCTAGCATGCATGCTAGCTAG'),
                (2, '21.11', 'TRANSCRIPT_02', 'RNA', 45, 51.1,
                 'AUGGUGCAUCUGACUCCUGAGGAGAAGUCUGCCGUUACUGCCCUG'),
                (2, '21.11', 'PRACTICE_01', 'DNA', 60, 45.0,
                 'ATGGTGCATCTGACTCCTGAGGAGAAGTCTGCCGTTACTGCCCTGTGGGGCAAGGTG')
                """);

        st.executeUpdate("""
                INSERT INTO recent_analyses(user_id, title, seq_length, created_at) VALUES
                (1, 'LAC_RNA', 85, 0),
                (1, 'HBB_SAMPLE', 120, 0),
                (2, 'TRANSCRIPT_02', 45, 0),
                (2, 'PRACTICE_01', 60, 0)
                """);

        st.executeUpdate("""
                INSERT INTO reference_sequences(title, seq_type, sequence, organism_name, organism_group, biological_role) VALUES
                ('Учебный РНК-фрагмент оболочки', 'RNA', 'GGCCAAUUGGAAUUCCGG',
                 'Модельный вирусный фрагмент', 'Вирус',
                 'Учебный пример РНК-участка для сравнения вторичных мотивов и GC-состава'),
                ('Сигнальный старт-кодон мРНК', 'RNA', 'AUGGCUAAGCUGACCUGAAUUC',
                 'Человек (Homo sapiens)', 'Млекопитающее',
                 'Запускает трансляцию белка и задаёт начальный рамковый участок'),
                ('Промоторный бокс инициации', 'DNA', 'TATAAA',
                 'Пекарские дрожжи (Saccharomyces cerevisiae)', 'Гриб',
                 'Помогает РНК-полимеразе начать транскрипцию гена у эукариот'),
                ('Участок lac-оперона', 'DNA', 'ATGACCATGATTACGCCAAGCTTTCCAGTC',
                 'Кишечная палочка (Escherichia coli)', 'Бактерия',
                 'Связаны с регуляцией и усвоением лактозы у бактерий'),
                ('Фрагмент β-глобина (HBB)', 'DNA', 'ATGGTGCATCTGACTCCTGAGGAGAAGTCT',
                 'Человек (Homo sapiens)', 'Млекопитающее',
                 'Кодирует фрагмент β-цепи гемоглобина для переноса кислорода в крови')
                """);
    }
}