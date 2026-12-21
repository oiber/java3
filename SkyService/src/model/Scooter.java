package model;

public abstract class Scooter {
    public static final String TARIFF_MINUTE = "MINUTE";
    public static final String TARIFF_HOURLY = "HOURLY";
    public static final String TARIFF_DAILY = "DAILY";

    private static final double MINUTE_MULTIPLIER = 1.0;
    private static final double HOURLY_MULTIPLIER = 2.0;
    private static final double DAILY_MULTIPLIER = 5.0;
    private static final double PREMIUM_HELMET_MULTIPLIER = 1.5; // премиум шлем дороже на 50%
    private static final double MIN_BASE_PRICE = 100.0;

    private final String model;
    private final double basePrice;
    private String tariff;
    private Helmet appliedHelmet = null;

    /** Основной конструктор. */
    protected Scooter(String model, double basePrice, String tariff) {
        if (model == null || model.isBlank()) {
            throw new IllegalArgumentException("Модель не может быть пустой");
        }
        this.model = model;
        if (basePrice <= 0) {
            System.out.println("[WARNING] Базовая цена должна быть > 0 (передано " + basePrice
                    + "). Установлена минимальная цена " + MIN_BASE_PRICE);
            this.basePrice = MIN_BASE_PRICE;
        } else {
            this.basePrice = basePrice;
        }
        this.tariff = tariff;
    }

    /** Дополнительный конструктор: тариф по умолчанию — поминутный. */
    protected Scooter(String model, double basePrice) {
        this(model, basePrice, TARIFF_MINUTE);
    }

    /** 1) Расчёт стоимости без шлема — у каждого типа клиента своя логика. */
    public abstract double calculateFinalPrice();

    /** 2) Обычный шлем. */
    public double calculateFinalPrice(Helmet helmet) {
        return calculateFinalPrice(helmet, false);
    }

    /** 3) Шлем, премиум стоит x1.5. */
    public double calculateFinalPrice(Helmet helmet, boolean isPremium) {
        if (helmet == null) {
            throw new IllegalArgumentException("Шлем не может быть null");
        }
        appliedHelmet = helmet;
        double helmetCost = isPremium
                ? helmet.getPrice() * PREMIUM_HELMET_MULTIPLIER
                : helmet.getPrice();
        return round(calculateFinalPrice() + helmetCost);
    }

    /** Коэффициент тарифа (многострочный switch с yield). */
    protected double getTariffMultiplier() {
        return switch (tariff == null ? "" : tariff) {
            case TARIFF_MINUTE -> MINUTE_MULTIPLIER;
            case TARIFF_HOURLY -> HOURLY_MULTIPLIER;
            case TARIFF_DAILY -> DAILY_MULTIPLIER;
            default -> {
                System.out.println("[ADMIN WARNING] Неизвестный тариф '" + tariff
                        + "' у самоката " + model + ". Применён коэффициент 1.0");
                yield 1.0;
            }
        };
    }

    protected static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public String getModel() {
        return model;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public String getTariff() {
        return tariff;
    }

    public void setTariff(String tariff) {
        this.tariff = tariff;
    }

    public Helmet getAppliedHelmet() {
        return appliedHelmet;
    }
}
