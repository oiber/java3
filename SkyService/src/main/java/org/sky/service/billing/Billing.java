package org.sky.service.billing;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.sky.service.exception.DuplicateSubscriptionException;
import org.sky.service.exception.InsufficientFundsException;
import org.sky.service.exception.InvalidEmailException;
import org.sky.service.exception.PromoCodeExpiredException;
import org.sky.service.exception.SubscriptionNotFoundException;
import org.sky.service.model.Scooter;
import org.sky.service.service.NotificationService;

public class Billing {
    private final Map<String, Scooter> database = new HashMap<>();
    private final Map<String, Double> balances = new HashMap<>();
    private final NotificationService notificationService;

    public Billing(NotificationService service) {
        if (service == null) {
            throw new IllegalArgumentException("Нет сервиса уведомлений");
        }
        this.notificationService = service;
    }

    public Map<String, Scooter> getDatabase() {
        return database;
    }

    public void registerSubscription(String email, Scooter sub, double balance) throws DuplicateSubscriptionException {
        if (email == null || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new InvalidEmailException("Некорректный email");
        }
        if (sub == null || !Double.isFinite(balance) || balance < 0) {
            throw new IllegalArgumentException("Некорректные данные регистрации");
        }
        if (database.containsKey(email)) {
            throw new DuplicateSubscriptionException("Email уже зарегистрирован");
        }
        database.put(email, sub);
        balances.put(email, balance);
    }

    public void processPaymentByEmail(String email) throws SubscriptionNotFoundException,
            PromoCodeExpiredException, InsufficientFundsException {
        Scooter sub = database.get(email);
        if (sub == null) {
            throw new SubscriptionNotFoundException("Пользователь с email " + email + " не зарегистрирован");
        }
        double price = sub.calculateFinalPrice();
        double balance = balances.get(email);
        if (balance < price) {
            throw new InsufficientFundsException("Недостаточно средств");
        }
        balances.put(email, balance - price);
        notificationService.sendNotification("Оплата аренды: " + price + " руб.", email);
    }

    public List<Scooter> findVipClients(double minAmount) {
        return database.values().stream()
                .filter(sub -> {
                    try {
                        return sub.calculateFinalPrice() > minAmount;
                    } catch (PromoCodeExpiredException e) {
                        return false;
                    }
                })
                .toList();
    }

    public double calculateTotalRevenue() {
        return database.values().stream()
                .mapToDouble(sub -> {
                    try {
                        return sub.calculateFinalPrice();
                    } catch (PromoCodeExpiredException e) {
                        return 0.0;
                    }
                })
                .sum();
    }

    public long countByTariff(String tariff) {
        return database.values().stream()
                .map(Scooter::getTariff)
                .filter(tariff::equals)
                .count();
    }

    public Map<String, Long> groupCountByTariff() {
        return database.values().stream()
                .collect(Collectors.groupingBy(Scooter::getTariff, Collectors.counting()));
    }
}
