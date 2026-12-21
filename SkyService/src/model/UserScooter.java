package model;

public class UserScooter extends Scooter {

    public UserScooter(String model, double basePrice, String tariff) {
        super(model, basePrice, tariff);
    }

    public UserScooter(String model, double basePrice) {
        super(model, basePrice);
    }

    @Override
    public double calculateFinalPrice() {
        return Scooter.round(getBasePrice() * getTariffMultiplier());
    }
}
