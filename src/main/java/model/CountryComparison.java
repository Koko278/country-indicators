package model;

// Здесь храним результат третьего задания.
// Для каждого показателя в двух массивах под одним номером
// лежат значение страны и среднее по двум регионам.
public class CountryComparison {
    private final String country;
    private final double deviation;
    private final double[] values;
    private final double[] averages;

    // Сохраняем результат запроса
    public CountryComparison(String country, double deviation, double[] values, double[] averages) {
        this.country = country;
        this.deviation = deviation;
        this.values = values;
        this.averages = averages;
    }

    // Название страны
    public String getCountry() {
        return country;
    }

    // Сумма абсолютных отклонений
    public double getDeviation() {
        return deviation;
    }

    // Показатель страны
    public double getValue(int index) {
        return values[index];
    }

    // Среднее по двум регионам
    public double getAverage(int index) {
        return averages[index];
    }
}
