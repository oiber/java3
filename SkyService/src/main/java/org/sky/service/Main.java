package org.sky.service;

import java.time.LocalDate;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import net.datafaker.Faker;
import org.sky.service.billing.Billing;
import org.sky.service.exception.DuplicateSubscriptionException;
import org.sky.service.exception.InsufficientFundsException;
import org.sky.service.exception.InvalidSubscriptionException;
import org.sky.service.exception.PromoCodeExpiredException;
import org.sky.service.exception.SubscriptionNotFoundException;
import org.sky.service.model.CorporateScooter;
import org.sky.service.model.PromoCode;
import org.sky.service.model.Scooter;
import org.sky.service.model.UserScooter;
import org.sky.service.service.impl.EmailNotification;

public class Main {
    public static void main(String[] args) {
        Billing billing = new Billing(new EmailNotification());
        populateUsers(billing, 55);

        System.out.println("Всего записей: " + billing.getDatabase().size());
        System.out.println("Общая выручка: " + billing.calculateTotalRevenue());
        System.out.println("VIP (> 500): " + billing.findVipClients(500.0).size());
        System.out.println("По тарифам: " + billing.groupCountByTariff());

        try {
            billing.processPaymentByEmail("fake@mail.com");
        } catch (SubscriptionNotFoundException | PromoCodeExpiredException | InsufficientFundsException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        try {
            new UserScooter("Xiaomi", -10);
        } catch (InvalidSubscriptionException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private static void populateUsers(Billing billing, int count) {
        Faker faker = new Faker(Locale.ENGLISH);
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        String[] tariffs = {Scooter.TARIFF_MINUTE, Scooter.TARIFF_HOURLY, Scooter.TARIFF_DAILY};

        int created = 0;
        while (created < count) {
            String email = created + "_" + faker.internet().emailAddress();
            String model = faker.brand().car() + " " + faker.device().modelName();
            String tariff = tariffs[rnd.nextInt(tariffs.length)];
            double basePrice = 80.0 + rnd.nextInt(150);

            Scooter scooter = rnd.nextBoolean()
                    ? UserScooter.builder().model(model).basePrice(basePrice).tariff(tariff).build()
                    : CorporateScooter.builder()
                            .model(model)
                            .basePrice(basePrice)
                            .tariff(tariff)
                            .activeScootersCount(1 + rnd.nextInt(5))
                            .build();

            if (rnd.nextInt(3) == 0) {
                scooter.addPromo(new PromoCode("SAVE10", 10.0, LocalDate.now().plusDays(15)));
            }

            try {
                billing.registerSubscription(email, scooter, 50_000.0);
                created++;
            } catch (DuplicateSubscriptionException ignored) {
                // повторяющийся email пропускаем
            }
        }
    }
}
