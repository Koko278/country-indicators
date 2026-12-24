package database;

import model.CountryIndicators;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

// Сначала сохраняем регион и страну. Потом записываем показатели за год.
// При ошибке отменяем всю загрузку.
public class CountryRepository {
    private final Connection connection;

    // Используем открытое подключение
    public CountryRepository(Connection connection) {
        this.connection = connection;
    }

    // Сохраняем весь список за одну транзакцию
    public void saveAll(List<CountryIndicators> countries, int year) throws SQLException {
        String regionSql = "INSERT INTO regions(name) VALUES (?) ON CONFLICT(name) DO NOTHING";
        String countrySql = """
                INSERT INTO countries(name, region) VALUES (?, ?)
                ON CONFLICT(name) DO UPDATE SET region = excluded.region
                """;
        String indicatorsSql = """
                INSERT OR REPLACE INTO indicators(country, year, happiness_rank, happiness_score,
                    standard_error, economy, family, health, freedom, trust, generosity, dystopia_residual)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        connection.setAutoCommit(false);
        try (PreparedStatement region = connection.prepareStatement(regionSql);
             PreparedStatement country = connection.prepareStatement(countrySql);
             PreparedStatement indicators = connection.prepareStatement(indicatorsSql)) {
            for (CountryIndicators row : countries) {
                region.setString(1, row.getRegion());
                region.executeUpdate();

                country.setString(1, row.getCountry());
                country.setString(2, row.getRegion());
                country.executeUpdate();

                saveIndicators(indicators, row, year);
            }
            connection.commit();
        } catch (SQLException | RuntimeException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }

    // Записываем показатели одной страны
    private void saveIndicators(PreparedStatement statement, CountryIndicators row, int year)
            throws SQLException {
        statement.setString(1, row.getCountry());
        statement.setInt(2, year);
        statement.setInt(3, row.getHappinessRank());
        statement.setDouble(4, row.getHappinessScore());
        statement.setDouble(5, row.getStandardError());
        statement.setDouble(6, row.getEconomy());
        statement.setDouble(7, row.getFamily());
        statement.setDouble(8, row.getHealth());
        statement.setDouble(9, row.getFreedom());
        statement.setDouble(10, row.getTrust());
        statement.setDouble(11, row.getGenerosity());
        statement.setDouble(12, row.getDystopiaResidual());
        statement.executeUpdate();
    }
}
