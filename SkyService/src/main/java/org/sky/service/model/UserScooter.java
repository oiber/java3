package org.sky.service.model;

import lombok.experimental.SuperBuilder;
import org.sky.service.exception.PromoCodeExpiredException;

@SuperBuilder
public class UserScooter extends Scooter {
    public UserScooter(String model, double price, String tariff) {
        super(model, price, tariff);
    }

    public UserScooter(String model, double price) {
        this(model, price, TARIFF_MINUTE);
    }

    @Override
    public double calculateFinalPrice() throws PromoCodeExpiredException {
        return applyPromos(getBasePrice() * getTariffMultiplier());
    }
}
