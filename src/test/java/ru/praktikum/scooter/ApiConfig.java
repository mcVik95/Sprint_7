package ru.praktikum.scooter;

public final class ApiConfig {
    public static final String BASE_URL = System.getProperty(
            "baseUrl", "https://qa-scooter.praktikum-services.ru");

    private ApiConfig() {
    }
}
