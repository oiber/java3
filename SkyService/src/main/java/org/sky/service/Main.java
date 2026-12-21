package org.sky.service;
import java.time.LocalDate;
import org.sky.service.model.*;
import org.sky.service.billing.Billing;
import org.sky.service.exception.*;
import org.sky.service.service.impl.EmailNotification;
public class Main {
    public static void main(String[] args) {
        Billing billing=new Billing(new EmailNotification());
        try {
            Scooter user=new UserScooter("Xiaomi Pro",100,Scooter.TARIFF_HOURLY);
            user.addPromo(new PromoCode("WELCOME",10,LocalDate.now().plusDays(30)));
            user.addPromo(new PromoCode("RIDE",5,LocalDate.now().plusDays(10)));
            Scooter corp=new CorporateScooter("Ninebot Max",120,Scooter.TARIFF_DAILY,5);
            corp.addPromo(new PromoCode("CORP",15,LocalDate.now().plusDays(30)));
            corp.addPromo(new PromoCode("TEAM",5,LocalDate.now().plusDays(10)));
            billing.registerSubscription("user@mail.com",user,1000);
            billing.registerSubscription("company@mail.com",corp,10000);
        } catch (DuplicateSubscriptionException e) { System.out.println(e.getMessage()); }
        try {
            billing.processPaymentByEmail("user@mail.com");
        } catch (SubscriptionNotFoundException | PromoCodeExpiredException | InsufficientFundsException e) {
            System.out.println(e.getMessage());
        }
        try {
            billing.processPaymentByEmail("fake@mail.com");
        } catch (SubscriptionNotFoundException | PromoCodeExpiredException | InsufficientFundsException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
        try {
            new UserScooter("Xiaomi", -10);
        } catch (InvalidSubscriptionException e) { System.out.println("Ошибка: " + e.getMessage()); }
        System.out.println("Программа продолжает работу.");
    }
}
