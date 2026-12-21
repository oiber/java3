package org.sky.service.model;

public record Helmet(String name, double price) {
    public Helmet {
        if (name == null || name.isBlank() || !Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Некорректные данные шлема");
        }
    }
}
