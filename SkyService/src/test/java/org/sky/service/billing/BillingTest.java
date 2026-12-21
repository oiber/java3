package org.sky.service.billing;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.sky.service.exception.DuplicateSubscriptionException;
import org.sky.service.exception.InvalidSubscriptionException;
import org.sky.service.exception.PromoCodeExpiredException;
import org.sky.service.exception.SubscriptionNotFoundException;
import org.sky.service.model.CorporateScooter;
import org.sky.service.model.Helmet;
import org.sky.service.model.PromoCode;
import org.sky.service.model.Scooter;
import org.sky.service.model.UserScooter;
import org.sky.service.service.impl.EmailNotification;

class BillingTest {
    private Billing billing;

    @BeforeEach
    void setUp() {
        billing = new Billing(new EmailNotification());
    }

    @Test
    void calculateFinalPrice_withTariffHelmetAndPromo_returnsExpectedValue() throws PromoCodeExpiredException {
        UserScooter scooter = new UserScooter("Xiaomi Pro", 100.0, Scooter.TARIFF_HOURLY);
        scooter.addPromo(new PromoCode("WELCOME", 10.0, LocalDate.now().plusDays(10)));
        Helmet helmet = new Helmet("Urban", 50.0);

        double result = scooter.calculateFinalPrice(helmet, false);

        assertEquals(230.0, result, 0.001);
    }

    @Test
    void invalidPriceAndMissingEmail_throwExpectedExceptions() {
        assertThrows(InvalidSubscriptionException.class, () -> new UserScooter("Xiaomi", -10.0));
        assertThrows(SubscriptionNotFoundException.class, () -> billing.processPaymentByEmail("missing@mail.com"));
    }

    @Test
    void findVipClients_returnsOnlyAboveThreshold() throws DuplicateSubscriptionException {
        billing.registerSubscription("low@mail.com", new UserScooter("Low", 100.0, Scooter.TARIFF_MINUTE), 1000);
        billing.registerSubscription("vip@mail.com", new CorporateScooter("Corp", 200.0, Scooter.TARIFF_DAILY, 2), 5000);

        List<Scooter> vips = billing.findVipClients(1000.0);

        assertEquals(1, vips.size());
        assertEquals("Corp", vips.get(0).getModel());
    }

    @Test
    void calculateTotalRevenue_sumsKnownSubscriptions() throws DuplicateSubscriptionException {
        billing.registerSubscription("a@mail.com", new UserScooter("A", 100.0, Scooter.TARIFF_MINUTE), 1000);
        billing.registerSubscription("b@mail.com", new UserScooter("B", 100.0, Scooter.TARIFF_HOURLY), 1000);

        assertEquals(300.0, billing.calculateTotalRevenue(), 0.001);
    }

    @Test
    void groupCountByTariff_countsByTariffCorrectly() throws DuplicateSubscriptionException {
        billing.registerSubscription("u1@mail.com", new UserScooter("M1", 50.0, Scooter.TARIFF_DAILY), 1000);
        billing.registerSubscription("u2@mail.com", new UserScooter("M2", 60.0, Scooter.TARIFF_DAILY), 1000);

        Map<String, Long> grouped = billing.groupCountByTariff();

        assertEquals(2L, grouped.get(Scooter.TARIFF_DAILY));
    }

    @Test
    void expiredPromoCode_throwsPromoCodeExpiredException() {
        UserScooter scooter = new UserScooter("Xiaomi", 100.0, Scooter.TARIFF_MINUTE);
        scooter.addPromo(new PromoCode("OLD", 20.0, LocalDate.now().minusDays(1)));

        assertThrows(PromoCodeExpiredException.class, scooter::calculateFinalPrice);
    }
}
