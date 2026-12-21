import model.CorporateScooter;
import model.Helmet;
import model.Scooter;
import model.UserScooter;
import service.NotificationService;
import service.impl.EmailNotification;
import service.impl.SmsNotification;

import java.util.Locale;


public class ScooterRegistry {
    private static int totalOrdersCount = 0;
    private static double totalRevenue = 0.0;

    private final NotificationService notificationService; // тип интерфейса!

    /** Внедрение зависимости через конструктор (Dependency Injection). */
    public ScooterRegistry(NotificationService notificationService) {
        if (notificationService == null) {
            throw new IllegalArgumentException("Сервис уведомлений не может быть null");
        }
        this.notificationService = notificationService;
    }

    /** Фиксирует оплату и отправляет чек клиенту. */
    public void processPayment(Scooter scooter, String contact, double finalPrice) {
        if (scooter == null) {
            throw new IllegalArgumentException("Самокат не может быть null");
        }
        if (finalPrice < 0) {
            throw new IllegalArgumentException("Сумма оплаты не может быть отрицательной");
        }
        totalOrdersCount++;
        totalRevenue += finalPrice;
        notificationService.sendNotification(
                String.format(Locale.US, "Оплата аренды %s на сумму %.2f руб. принята",
                        scooter.getModel(), finalPrice),
                contact);
    }

    public static int getTotalOrdersCount() {
        return totalOrdersCount;
    }

    public static double getTotalRevenue() {
        return totalRevenue;
    }

    public static void printGlobalStats() {
        System.out.println("===== Глобальная статистика =====");
        System.out.printf(Locale.US, "Заказов оформлено: %d%n", totalOrdersCount);
        System.out.printf(Locale.US, "Суммарная выручка: %.2f руб.%n", totalRevenue);
        System.out.println("=================================");
    }

    public static void main(String[] args) {
        Helmet helmet = new Helmet("Городской шлем", 50.0);

        // 1) SMS + физлицо
        ScooterRegistry smsRegistry = new ScooterRegistry(new SmsNotification());
        Scooter userScooter = new UserScooter("Xiaomi Pro", 100.0, Scooter.TARIFF_HOURLY);
        double userPrice = userScooter.calculateFinalPrice(helmet, true);
        smsRegistry.processPayment(userScooter, "+79991234567", userPrice);

        // 2) Email + корпоративный клиент, 5 самокатов
        ScooterRegistry emailRegistry = new ScooterRegistry(new EmailNotification());
        Scooter corpScooter = new CorporateScooter("Ninebot Max", 120.0, Scooter.TARIFF_DAILY, 5);
        double corpPrice = corpScooter.calculateFinalPrice(helmet, true); // выдаст предупреждение
        emailRegistry.processPayment(corpScooter, "manager@company.ru", corpPrice);

        // 3) Проверки некорректных данных
        Scooter badPrice = new UserScooter("Kugoo S3", -10.0);                 // цена -> 100.0
        Scooter badCount = new CorporateScooter("Kugoo G2", 90.0, Scooter.TARIFF_MINUTE, 0); // -> 1
        smsRegistry.processPayment(badPrice, "12345", badPrice.calculateFinalPrice());        // плохой номер
        emailRegistry.processPayment(badCount, "wrong-email", badCount.calculateFinalPrice()); // плохой email

        printGlobalStats();
    }
}
