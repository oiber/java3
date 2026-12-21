package org.sky.service.model;
import java.util.*;
import org.sky.service.exception.*;
public abstract class Scooter {
    public static final String TARIFF_MINUTE="MINUTE", TARIFF_HOURLY="HOURLY", TARIFF_DAILY="DAILY";
    private final String model;
    private final double basePrice;
    private final String tariff;
    private final List<PromoCode> appliedPromos = new ArrayList<>();
    protected Scooter(String model, double basePrice, String tariff) {
        if (model == null || model.isBlank() || !Double.isFinite(basePrice) || basePrice <= 0)
            throw new InvalidSubscriptionException("Некорректная модель или базовая цена");
        if (!TARIFF_MINUTE.equals(tariff) && !TARIFF_HOURLY.equals(tariff) && !TARIFF_DAILY.equals(tariff))
            throw new IllegalArgumentException("Неизвестный тариф");
        this.model=model; this.basePrice=basePrice; this.tariff=tariff;
    }
    public String getModel() { return model; }
    public double getBasePrice() { return basePrice; }
    public String getTariff() { return tariff; }
    protected double getTariffMultiplier() {
        return switch(tariff) { case TARIFF_HOURLY -> 2; case TARIFF_DAILY -> 5; default -> 1; };
    }
    public void addPromo(PromoCode promo) {
        if (promo == null) throw new IllegalArgumentException("Промокод null");
        appliedPromos.add(promo);
    }
    protected double applyPromos(double price) throws PromoCodeExpiredException {
        for (PromoCode promo : appliedPromos) price=promo.apply(price);
        return Math.round(price*100.0)/100.0;
    }
    public abstract double calculateFinalPrice() throws PromoCodeExpiredException;
    public double calculateFinalPrice(Helmet helmet, boolean premium) throws PromoCodeExpiredException {
        if (helmet == null) throw new IllegalArgumentException("Шлем null");
        return Math.round((calculateFinalPrice()+helmet.price()*(premium?1.5:1))*100.0)/100.0;
    }
}
