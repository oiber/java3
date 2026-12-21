package model;

public class Helmet {
    private final String name;
    private double price;

    public Helmet(String name, double price) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название шлема не может быть пустым");
        }
        this.name = name;
        setPrice(price); // валидация в одном месте
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Стоимость шлема не может быть отрицательной: " + price);
        }
        this.price = price;
    }
}
