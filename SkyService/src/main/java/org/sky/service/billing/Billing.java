package org.sky.service.billing;
import java.util.*;
import org.sky.service.model.Scooter;
import org.sky.service.exception.*;
import org.sky.service.service.NotificationService;
public class Billing {
    private final Map<String,Scooter> database = new HashMap<>();
    private final Map<String,Double> balances = new HashMap<>();
    private final NotificationService notificationService;
    public Billing(NotificationService service) {
        if (service == null) throw new IllegalArgumentException("Нет сервиса уведомлений");
        notificationService=service;
    }
    public void registerSubscription(String email,Scooter sub,double balance) throws DuplicateSubscriptionException {
        if (email == null || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+"))
            throw new InvalidEmailException("Некорректный email");
        if (sub == null || !Double.isFinite(balance) || balance < 0)
            throw new IllegalArgumentException("Некорректные данные регистрации");
        if (database.containsKey(email)) throw new DuplicateSubscriptionException("Email уже зарегистрирован");
        database.put(email,sub); balances.put(email,balance);
    }
    public void processPaymentByEmail(String email) throws SubscriptionNotFoundException,
            PromoCodeExpiredException, InsufficientFundsException {
        Scooter sub=database.get(email);
        if (sub == null) throw new SubscriptionNotFoundException("Пользователь с email " + email + " не зарегистрирован");
        double price=sub.calculateFinalPrice();
        double balance=balances.get(email);
        if (balance < price) throw new InsufficientFundsException("Недостаточно средств");
        balances.put(email,balance-price);
        notificationService.sendNotification("Оплата аренды: " + price + " руб.",email);
    }
}
