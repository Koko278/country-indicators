package model;

// Один объект хранит данные одной страны из строки CSV.
// Каждое поле соответствует столбцу в CSV.
public class CountryIndicators {
    private final String country;
    private final String region;
    private final int happinessRank;
    private final double happinessScore;
    private final double standardError;
    private final double economy;
    private final double family;
    private final double health;
    private final double freedom;
    private final double trust;
    private final double generosity;
    private final double dystopiaResidual;

    // Заполняем данные страны
    public CountryIndicators(String country, String region, int happinessRank,
                             double happinessScore, double standardError, double economy,
                             double family, double health, double freedom, double trust,
                             double generosity, double dystopiaResidual) {
        this.country = country;
        this.region = region;
        this.happinessRank = happinessRank;
        this.happinessScore = happinessScore;
        this.standardError = standardError;
        this.economy = economy;
        this.family = family;
        this.health = health;
        this.freedom = freedom;
        this.trust = trust;
        this.generosity = generosity;
        this.dystopiaResidual = dystopiaResidual;
    }

    // Название страны
    public String getCountry() {
        return country;
    }

    // Регион страны
    public String getRegion() {
        return region;
    }

    // Место в рейтинге счастья
    public int getHappinessRank() {
        return happinessRank;
    }

    // Индекс счастья
    public double getHappinessScore() {
        return happinessScore;
    }

    // Стандартная ошибка оценки
    public double getStandardError() {
        return standardError;
    }

    // Показатель экономики
    public double getEconomy() {
        return economy;
    }

    // Поддержка семьи
    public double getFamily() {
        return family;
    }

    // Показатель здоровья
    public double getHealth() {
        return health;
    }

    // Свобода выбора
    public double getFreedom() {
        return freedom;
    }

    // Доверие к правительству
    public double getTrust() {
        return trust;
    }

    // Показатель щедрости
    public double getGenerosity() {
        return generosity;
    }

    // Остаток из столбца Dystopia Residual
    public double getDystopiaResidual() {
        return dystopiaResidual;
    }
}
