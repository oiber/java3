package org.sky.service.model;

import lombok.Getter;
import lombok.experimental.SuperBuilder;
import org.sky.service.exception.PromoCodeExpiredException;

@Getter
@SuperBuilder
public class CorporateScooter extends Scooter {
    private final int activeScootersCount;

    public CorporateScooter(String model, double price, String tariff, int count) {
        super(model, price, tariff);
        if (count < 1) {
            throw new IllegalArgumentException("Количество должно быть >= 1");
        }
        this.activeScootersCount = count;
    }

    @Override
    public double calculateFinalPrice() throws PromoCodeExpiredException {
        return applyPromos(getBasePrice() * getTariffMultiplier() * activeScootersCount);
    }

    @Override
    public double calculateFinalPrice(Helmet helmet, boolean premium) throws PromoCodeExpiredException {
        if (premium) {
            System.out.println("Премиум-шлем недоступен корпоративному клиенту");
        }
        return super.calculateFinalPrice(helmet, false);
    }
}
