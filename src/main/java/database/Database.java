package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

// Здесь открываем базу SQLite и создаём три таблицы.
// У каждой страны есть регион. Показатели храним отдельно по годам.
public class Database {
    // Открываем базу SQLite
    public static Connection connect(String file) throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:" + file);
    }

    // Создаём таблицы и включаем проверку связей
    public static void createTables(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS regions (
                        name TEXT PRIMARY KEY NOT NULL
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS countries (
                        name TEXT PRIMARY KEY NOT NULL,
                        region TEXT NOT NULL REFERENCES regions(name)
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS indicators (
                        country TEXT NOT NULL REFERENCES countries(name),
                        year INTEGER NOT NULL,
                        happiness_rank INTEGER NOT NULL,
                        happiness_score REAL NOT NULL,
                        standard_error REAL NOT NULL,
                        economy REAL NOT NULL,
                        family REAL NOT NULL,
                        health REAL NOT NULL,
                        freedom REAL NOT NULL,
                        trust REAL NOT NULL,
                        generosity REAL NOT NULL,
                        dystopia_residual REAL NOT NULL,
                        PRIMARY KEY (country, year)
                    )
                    """);
        }
    }
}
