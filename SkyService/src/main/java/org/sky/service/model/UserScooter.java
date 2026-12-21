package org.sky.service.model;
import org.sky.service.exception.PromoCodeExpiredException;
public class UserScooter extends Scooter {
    public UserScooter(String model,double price,String tariff) { super(model,price,tariff); }
    public UserScooter(String model,double price) { this(model,price,TARIFF_MINUTE); }
    @Override public double calculateFinalPrice() throws PromoCodeExpiredException {
        return applyPromos(getBasePrice()*getTariffMultiplier());
    }
}
