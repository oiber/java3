package model;

public class CorporateScooter extends Scooter {
    private final int activeScootersCount;

    public CorporateScooter(String model, double basePrice, String tariff, int activeScootersCount) {
        super(model, basePrice, tariff);
        if (activeScootersCount < 1) {
            System.out.println("[WARNING] Количество самокатов должно быть >= 1 (передано "
                    + activeScootersCount + "). Установлено значение 1");
            this.activeScootersCount = 1;
        } else {
            this.activeScootersCount = activeScootersCount;
        }
    }

    @Override
    public double calculateFinalPrice() {
        return Scooter.round(getBasePrice() * getTariffMultiplier() * activeScootersCount);
    }

    /** Корпорациям премиум-шлем не применяется: предупреждение и стандартная цена. */
    @Override
    public double calculateFinalPrice(Helmet helmet, boolean isPremium) {
        if (isPremium) {
            System.out.println("[WARNING] Премиум-шлем недоступен корпоративным клиентам. "
                    + "Применена стандартная цена.");
        }
        return super.calculateFinalPrice(helmet, false);
    }

    public int getActiveScootersCount() {
        return activeScootersCount;
    }
}
