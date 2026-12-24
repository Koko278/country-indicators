package view;

import model.CountryComparison;

import java.util.Locale;
import java.util.Map;

// Выводим показатели экономики в порядке первого графика.
// Дальше показываем ответы на второе и третье задания.
public class ConsoleReport {
    // Печатаем результаты трёх заданий
    public static void print(Map<String, Double> economy, Map<String, Double> regional,
                             CountryComparison closest) {
        Locale ru = Locale.forLanguageTag("ru");
        System.out.println("1. Показатель экономики по странам");
        for (String country : economy.keySet()) {
            System.out.printf(ru, "%-26s %.5f%n", country, economy.get(country));
        }

        System.out.println("2. Латинская Америка и Карибский бассейн, Восточная Азия");
        if (!regional.isEmpty()) {
            Map.Entry<String, Double> first = regional.entrySet().iterator().next();
            System.out.printf(ru, "%s. Максимальный показатель экономики: %.5f%n", first.getKey(), first.getValue());
        }

        System.out.println("3. Западная Европа и Северная Америка");
        if (closest != null) {
            System.out.printf(ru, "%s. Минимальная сумма абсолютных отклонений: %.5f%n",
                    closest.getCountry(), closest.getDeviation());
        }
    }
}
