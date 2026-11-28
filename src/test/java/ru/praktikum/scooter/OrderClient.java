package ru.praktikum.scooter;

import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.response.Response;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class OrderClient {

    @Step("Создать заказ с цветом самоката: {color}")
    public Response create(String color) {
        Map<String, Object> body = new HashMap<>();
        body.put("firstName", TestData.ORDER_FIRST_NAME);
        body.put("lastName", TestData.ORDER_LAST_NAME);
        body.put("address", TestData.ORDER_ADDRESS);
        body.put("metroStation", TestData.ORDER_METRO_STATION);
        body.put("phone", TestData.uniquePhone());
        body.put("rentTime", TestData.ORDER_RENT_TIME);
        body.put("deliveryDate", TestData.deliveryDate());
        body.put("comment", TestData.ORDER_COMMENT);
        if (color != null) {
            body.put("color", color.isEmpty() ? Collections.emptyList() : List.of(color.split(",")));
        }

        return given()
                .baseUri(ApiConfig.BASE_URL)
                .filter(new AllureRestAssured())
                .contentType("application/json")
                .body(body)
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
