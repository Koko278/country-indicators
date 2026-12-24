package parser;

import com.opencsv.CSVReaderHeaderAware;
import com.opencsv.exceptions.CsvValidationException;
import model.CountryIndicators;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Этот класс читает CSV с помощью OpenCSV.
// Значения берём по названиям столбцов.
// Из каждой строки с данными получаем одну страну.
public class CountryCsvReader {
    // Читаем страны из файла
    public List<CountryIndicators> readCountries() throws IOException {
        InputStream input = getClass().getResourceAsStream("/countries-2015.csv");
        if (input == null) {
            throw new IOException("Не найден файл countries-2015.csv");
        }
        List<CountryIndicators> countries = new ArrayList<>();
        try (InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8);
             CSVReaderHeaderAware csv = new CSVReaderHeaderAware(reader)) {
            Map<String, String> row;
            while ((row = csv.readMap()) != null) {
                countries.add(parseCountry(row));
            }
        } catch (CsvValidationException | IllegalArgumentException e) {
            // Первую строку занимают заголовки. Данные начинаются со второй.
            throw new IOException("Ошибка в строке " + (countries.size() + 2) + ": " + e.getMessage(), e);
        }
        if (countries.isEmpty()) {
            throw new IOException("В CSV нет данных о странах");
        }
        return countries;
    }

    // Создаём объект страны
    private CountryIndicators parseCountry(Map<String, String> row) {
        return new CountryIndicators(
                value(row, "Country"),
                value(row, "Region"),
                Integer.parseInt(value(row, "Happiness Rank")),
                number(row, "Happiness Score"),
                number(row, "Standard Error"),
                number(row, "Economy (GDP per Capita)"),
                number(row, "Family"),
                number(row, "Health (Life Expectancy)"),
                number(row, "Freedom"),
                number(row, "Trust (Government Corruption)"),
                number(row, "Generosity"),
                number(row, "Dystopia Residual")
        );
    }

    // Проверяем ячейку на пустоту
    private String value(Map<String, String> row, String column) {
        String text = row.get(column);
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Нет значения в столбце " + column);
        }
        return text.trim();
    }

    // Преобразуем текст в число
    private double number(Map<String, String> row, String column) {
        double result = Double.parseDouble(value(row, column));
        if (!Double.isFinite(result)) {
            throw new IllegalArgumentException("Некорректное число в столбце " + column);
        }
        return result;
    }
}
