package org.sky.service.model;

import java.util.ArrayList;
import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.SuperBuilder;
import org.sky.service.exception.InvalidSubscriptionException;
import org.sky.service.exception.PromoCodeExpiredException;

@Getter
@SuperBuilder
public abstract class Scooter {
    public static final String TARIFF_MINUTE = "MINUTE";
    public static final String TARIFF_HOURLY = "HOURLY";
    public static final String TARIFF_DAILY = "DAILY";

    private final String model;
    private final double basePrice;
    private final String tariff;

    @Builder.Default
    private final List<PromoCode> appliedPromos = new ArrayList<>();

    protected Scooter(String model, double basePrice, String tariff) {
        if (model == null || model.isBlank() || !Double.isFinite(basePrice) || basePrice <= 0) {
            throw new InvalidSubscriptionException("Некорректная модель или базовая цена");
        }
        if (!TARIFF_MINUTE.equals(tariff) && !TARIFF_HOURLY.equals(tariff) && !TARIFF_DAILY.equals(tariff)) {
            throw new IllegalArgumentException("Неизвестный тариф");
        }
        this.model = model;
        this.basePrice = basePrice;
        this.tariff = tariff;
        this.appliedPromos = new ArrayList<>();
    }

    protected double getTariffMultiplier() {
        return switch (tariff) {
            case TARIFF_HOURLY -> 2;
            case TARIFF_DAILY -> 5;
            default -> 1;
        };
    }

    public void addPromo(PromoCode promo) {
        if (promo == null) {
            throw new IllegalArgumentException("Промокод null");
        }
        appliedPromos.add(promo);
    }

    protected double applyPromos(double price) throws PromoCodeExpiredException {
        double current = price;
        for (PromoCode promo : appliedPromos) {
            current = promo.apply(current);
        }
        return Math.round(current * 100.0) / 100.0;
    }

    public abstract double calculateFinalPrice() throws PromoCodeExpiredException;

    public double calculateFinalPrice(Helmet helmet, boolean premium) throws PromoCodeExpiredException {
        if (helmet == null) {
            throw new IllegalArgumentException("Шлем null");
        }
        return Math.round((calculateFinalPrice() + helmet.price() * (premium ? 1.5 : 1)) * 100.0) / 100.0;
    }
}
