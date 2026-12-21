package org.sky.service.model;
import org.sky.service.exception.PromoCodeExpiredException;
public class CorporateScooter extends Scooter {
    private final int activeScootersCount;
    public CorporateScooter(String model,double price,String tariff,int count) {
        super(model,price,tariff);
        if (count < 1) throw new IllegalArgumentException("Количество должно быть >= 1");
        activeScootersCount=count;
    }
    public int getActiveScootersCount() { return activeScootersCount; }
    @Override public double calculateFinalPrice() throws PromoCodeExpiredException {
        return applyPromos(getBasePrice()*getTariffMultiplier()*activeScootersCount);
    }
    @Override public double calculateFinalPrice(Helmet helmet, boolean premium) throws PromoCodeExpiredException {
        if (premium) System.out.println("Премиум-шлем недоступен корпоративному клиенту");
        return super.calculateFinalPrice(helmet,false);
    }
}
