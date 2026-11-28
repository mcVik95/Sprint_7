package ru.praktikum.scooter;

import java.time.LocalDate;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class TestData {
    public static final String COURIER_PASSWORD = "pass123";
    public static final String WRONG_COURIER_PASSWORD = "wrong-password";
    public static final String COURIER_FIRST_NAME = "TestCourier";
    public static final String ORDER_FIRST_NAME = "Test";
    public static final String ORDER_LAST_NAME = "Courier";
    public static final String ORDER_ADDRESS = "Moscow, Test street, 1";
    public static final int ORDER_METRO_STATION = 4;
    public static final int ORDER_RENT_TIME = 2;
    public static final String ORDER_COMMENT = "API autotest";

    private TestData() {
    }

    public static String uniqueLogin() {
        return "qa_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
    }

    public static String uniquePhone() {
        int suffix = ThreadLocalRandom.current().nextInt(1_000_000_000);
        return "+7 9" + String.format("%09d", suffix);
    }

    public static String deliveryDate() {
        return LocalDate.now().plusDays(2).toString();
    }
}
