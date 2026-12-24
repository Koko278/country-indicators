package database;

import model.CountryComparison;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

// Здесь получаем данные для графиков и ответы для консоли.
// Первые два запроса сортируют страны по экономике.
// Третий находит страну с показателями ближе всего к средним.
public class CountryQueries {
    private final Connection connection;

    // Используем подключение к базе
    public CountryQueries(Connection connection) {
        this.connection = connection;
    }

    // Получаем показатели экономики всех стран
    public Map<String, Double> economyByCountry(int year) throws SQLException {
        String sql = """
                SELECT country, economy
                FROM indicators
                WHERE year = ?
                ORDER BY economy DESC, country
                """;
        return readEconomy(sql, year);
    }

    // Сравниваем экономику в двух регионах
    public Map<String, Double> regionalEconomy(int year) throws SQLException {
        String sql = """
                SELECT country, economy
                FROM indicators JOIN countries ON country = countries.name
                WHERE year = ? AND region IN ('Latin America and Caribbean', 'Eastern Asia')
                ORDER BY economy DESC, country
                """;
        return readEconomy(sql, year);
    }

    // Сохраняем порядок стран из запроса
    private Map<String, Double> readEconomy(String sql, int year) throws SQLException {
        Map<String, Double> economy = new LinkedHashMap<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, year);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    economy.put(result.getString("country"), result.getDouble("economy"));
                }
            }
        }
        return economy;
    }

    // Ищем минимальную сумму абсолютных отклонений
    public CountryComparison closestToAverage(int year) throws SQLException {
        String sql = """
                WITH selected AS (
                    SELECT country, economy, family, health, freedom, trust, generosity
                    FROM indicators JOIN countries ON country = countries.name
                    WHERE year = ? AND region IN ('Western Europe', 'North America')
                ),
                averages AS (
                    SELECT AVG(economy) AS avg_economy, AVG(family) AS avg_family,
                           AVG(health) AS avg_health, AVG(freedom) AS avg_freedom,
                           AVG(trust) AS avg_trust, AVG(generosity) AS avg_generosity
                    FROM selected
                )
                SELECT selected.*, averages.*,
                       ABS(economy - avg_economy) + ABS(family - avg_family)
                     + ABS(health - avg_health) + ABS(freedom - avg_freedom)
                     + ABS(trust - avg_trust) + ABS(generosity - avg_generosity) AS deviation
                FROM selected CROSS JOIN averages
                ORDER BY deviation, country
                LIMIT 1
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, year);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                String[] columns = {"economy", "family", "health", "freedom", "trust", "generosity"};
                double[] values = new double[columns.length];
                double[] averages = new double[columns.length];
                for (int i = 0; i < columns.length; i++) {
                    values[i] = result.getDouble(columns[i]);
                    averages[i] = result.getDouble("avg_" + columns[i]);
                }
                return new CountryComparison(result.getString("country"), result.getDouble("deviation"),
                        values, averages);
            }
        }
    }
}
