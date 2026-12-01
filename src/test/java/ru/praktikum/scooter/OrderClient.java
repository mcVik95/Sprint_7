package ru.praktikum.scooter;

import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.response.Response;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static io.restassured.RestAssured.given;

public class OrderClient {

    @Step("Создать заказ с цветом самоката: {color}")
    public Response create(String color) {
        List<String> colors = null;

        if (color != null) {
            colors = color.isEmpty()
                    ? Collections.emptyList()
                    : Arrays.asList(color.split(","));
        }

        OrderModel order = new OrderModel(
                TestData.ORDER_FIRST_NAME,
                TestData.ORDER_LAST_NAME,
                TestData.ORDER_ADDRESS,
                TestData.ORDER_METRO_STATION,
                TestData.uniquePhone(),
                TestData.ORDER_RENT_TIME,
                TestData.deliveryDate(),
                TestData.ORDER_COMMENT,
                colors
        );

        return given()
                .baseUri(ApiConfig.BASE_URL)
                .filter(new AllureRestAssured())
                .contentType("application/json")
                .body(order)
                .when()
                .post("/api/v1/orders");
    }

    @Step("Отменить заказ с track {track}")
    public Response cancel(int track) {
        return given()
                .baseUri(ApiConfig.BASE_URL)
                .filter(new AllureRestAssured())
                .queryParam("track", track)
                .when()
                .put("/api/v1/orders/cancel");
    }

    @Step("Получить список заказов")
    public Response getOrders(int limit, int page) {
        return given()
                .baseUri(ApiConfig.BASE_URL)
                .filter(new AllureRestAssured())
                .queryParam("limit", limit)
                .queryParam("page", page)
                .when()
                .get("/api/v1/orders");
    }
}
