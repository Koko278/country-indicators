package view;

import model.CountryComparison;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.AxisLocation;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.NumberTickUnit;
import org.jfree.chart.labels.ItemLabelAnchor;
import org.jfree.chart.labels.ItemLabelPosition;
import org.jfree.chart.labels.StandardCategoryItemLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.chart.ui.RectangleEdge;
import org.jfree.chart.ui.RectangleInsets;
import org.jfree.chart.ui.TextAnchor;
import org.jfree.data.category.DefaultCategoryDataset;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Paint;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Map;

// Здесь строим горизонтальные диаграммы с помощью JFreeChart.
// В заданиях по экономике на каждую страну приходится один столбец.
// В третьем задании рядом ставим показатель страны и среднее значение.
class IndicatorChart {
    private static final Color BLUE = new Color(32, 112, 178);
    private static final Color ORANGE = new Color(190, 83, 20);
    private static final Font LABEL_FONT = new Font("SansSerif", Font.PLAIN, 14);
    private static final Locale RU = Locale.forLanguageTag("ru");

    // Показываем страны в порядке из запроса
    static JComponent economy(String title, Map<String, Double> values, boolean highlightFirst) {
        if (values.isEmpty()) {
            return new JLabel("Нет данных за этот год", JLabel.CENTER);
        }
        DefaultCategoryDataset data = new DefaultCategoryDataset();
        for (Map.Entry<String, Double> entry : values.entrySet()) {
            data.addValue(entry.getValue(), "Экономика", entry.getKey());
        }
        BarRenderer bars = new BarRenderer() {
            // На втором графике выделяем первую страну
            @Override
            public Paint getItemPaint(int row, int column) {
                return highlightFirst && column == 0 ? ORANGE : BLUE;
            }
        };
        ChartPanel panel = createChart(title, data, bars, false);
        panel.setPreferredSize(new Dimension(800, 20 * values.size() + 75));
        JScrollPane scroll = new JScrollPane(panel);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        return scroll;
    }

    // Сравниваем шесть показателей со средними
    static ChartPanel comparison(CountryComparison result) {
        String[] names = {"Экономика", "Семья", "Здоровье", "Свобода", "Доверие", "Щедрость"};
        DefaultCategoryDataset data = new DefaultCategoryDataset();
        for (int i = 0; i < names.length; i++) {
            data.addValue(result.getValue(i), result.getCountry(), names[i]);
            data.addValue(result.getAverage(i), "Среднее по Западной Европе и Северной Америке", names[i]);
        }
        BarRenderer bars = new BarRenderer();
        bars.setSeriesPaint(0, BLUE);
        bars.setSeriesPaint(1, ORANGE);
        bars.setItemMargin(0.12);
        String title = "Ближе всего к средним показателям — " + result.getCountry();
        return createChart(title, data, bars, true);
    }

    // Настраиваем общий вид графиков
    private static ChartPanel createChart(String title, DefaultCategoryDataset data,
                                          BarRenderer bars, boolean comparison) {
        JFreeChart chart = ChartFactory.createBarChart(title, null, null, data,
                PlotOrientation.HORIZONTAL, comparison, false, false);
        chart.getTitle().setFont(new Font("SansSerif", Font.BOLD, 19));
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setRangeGridlinePaint(new Color(222, 230, 238));
        plot.setRangeAxisLocation(AxisLocation.TOP_OR_LEFT);
        NumberAxis axis = (NumberAxis) plot.getRangeAxis();
        DecimalFormat scale = new DecimalFormat("0.0", DecimalFormatSymbols.getInstance(RU));
        axis.setTickUnit(new NumberTickUnit(0.1, scale));
        axis.setUpperMargin(0.13);
        plot.getDomainAxis().setTickLabelFont(LABEL_FONT);
        plot.getDomainAxis().setLowerMargin(0);
        plot.getDomainAxis().setUpperMargin(0);
        plot.getDomainAxis().setCategoryMargin(0.32);
        if (comparison) {
            chart.getLegend().setPosition(RectangleEdge.TOP);
            chart.getLegend().setItemFont(new Font("SansSerif", Font.PLAIN, 15));
        }
        DecimalFormat format = new DecimalFormat("0.00000", DecimalFormatSymbols.getInstance(RU));
        bars.setDefaultItemLabelGenerator(new StandardCategoryItemLabelGenerator("{2}", format));
        bars.setDefaultPositiveItemLabelPosition(
                new ItemLabelPosition(ItemLabelAnchor.OUTSIDE3, TextAnchor.CENTER_LEFT));
        bars.setItemLabelInsets(new RectangleInsets(2, 5, 2, 5));
        bars.setDefaultItemLabelsVisible(true);
        bars.setDefaultItemLabelFont(LABEL_FONT);
        bars.setDefaultItemLabelPaint(Color.DARK_GRAY);
        bars.setBarPainter(new StandardBarPainter());
        bars.setShadowVisible(false);
        plot.setRenderer(bars);
        ChartPanel panel = new ChartPanel(chart, false);
        panel.setMinimumDrawWidth(800);
        panel.setMaximumDrawHeight(Integer.MAX_VALUE);
        panel.setMaximumDrawWidth(Integer.MAX_VALUE);
        panel.setMouseZoomable(false);
        panel.setPopupMenu(null);
        return panel;
    }
}
