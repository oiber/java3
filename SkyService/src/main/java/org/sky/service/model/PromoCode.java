package org.sky.service.model;

import java.time.LocalDate;
import org.sky.service.exception.InvalidPromoCodeException;
import org.sky.service.exception.PromoCodeExpiredException;

public record PromoCode(String code, double discount, LocalDate expirationDate) {
    public PromoCode {
        if (code == null || !code.matches("[A-Za-z0-9_-]+") || !Double.isFinite(discount)
                || discount < 0 || discount > 100 || expirationDate == null) {
            throw new InvalidPromoCodeException("Некорректный промокод");
        }
    }

    public double apply(double price) throws PromoCodeExpiredException {
        if (expirationDate.isBefore(LocalDate.now())) {
            throw new PromoCodeExpiredException("Промокод истёк: " + code);
        }
        return price * (1 - discount / 100);
    }
}
