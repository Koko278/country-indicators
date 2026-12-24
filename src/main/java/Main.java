import database.CountryQueries;
import database.CountryRepository;
import database.Database;
import model.CountryComparison;
import model.CountryIndicators;
import parser.CountryCsvReader;
import view.ConsoleReport;
import view.CountryCharts;

import javax.swing.SwingUtilities;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

// Здесь читаем CSV и сохраняем данные в SQLite.
// Потом выводим результаты в консоль и открываем графики.
public class Main {
    // Запускаем расчёты и показываем графики
    public static void main(String[] args) throws IOException, SQLException {
        int year = 2015;
        CountryCsvReader reader = new CountryCsvReader();
        List<CountryIndicators> countries = reader.readCountries();
        System.out.println("Загружено стран: " + countries.size());

        try (Connection connection = Database.connect("countries.db")) {
            Database.createTables(connection);
            CountryRepository repository = new CountryRepository(connection);
            repository.saveAll(countries, year);

            CountryQueries queries = new CountryQueries(connection);
            Map<String, Double> economy = queries.economyByCountry(year);
            Map<String, Double> regional = queries.regionalEconomy(year);
            CountryComparison closest = queries.closestToAverage(year);
            ConsoleReport.print(economy, regional, closest);
            SwingUtilities.invokeLater(() -> CountryCharts.show(economy, regional, closest, year));
        }
    }
}
