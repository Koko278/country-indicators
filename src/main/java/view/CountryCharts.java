package view;

import model.CountryComparison;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTabbedPane;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.util.Map;

// Здесь создаём окно с тремя вкладками.
// На первых двух показываем экономику стран.
// На третьей сравниваем найденную страну со средними значениями.
public class CountryCharts {
    // Открываем окно с графиками
    public static void show(Map<String, Double> economy, Map<String, Double> regional,
                            CountryComparison closest, int year) {
        JFrame window = new JFrame("Показатели стран за " + year + " год");
        window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        window.add(createTabs(economy, regional, closest, year));
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        window.setSize(Math.min(1080, screen.width), Math.min(800, screen.height));
        window.setLocationRelativeTo(null);
        window.setVisible(true);
    }

    // Добавляем по вкладке на каждое задание
    static JTabbedPane createTabs(Map<String, Double> economy, Map<String, Double> regional,
                                  CountryComparison closest, int year) {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.BOLD, 14));
        tabs.addTab("1. Все страны", IndicatorChart.economy(
                "Показатель экономики по странам за " + year + " год", economy, false));
        tabs.addTab("2. Максимум экономики", IndicatorChart.economy(
                "Латинская Америка и Карибский бассейн, Восточная Азия", regional, true));
        tabs.addTab("3. Сравнение со средними", closest == null
                ? new JLabel("Нет данных за этот год", JLabel.CENTER)
                : IndicatorChart.comparison(closest));
        return tabs;
    }
}
