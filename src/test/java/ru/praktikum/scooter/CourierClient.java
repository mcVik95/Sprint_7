package ru.praktikum.scooter;

import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class CourierClient {

    @Step("Отправить запрос на создание курьера")
    public Response create(String login, String password, String firstName) {
        Map<String, String> body = new HashMap<>();
        if (login != null) body.put("login", login);
        if (password != null) body.put("password", password);
        if (firstName != null) body.put("firstName", firstName);

        return given()
                .baseUri(ApiConfig.BASE_URL)
                .filter(new AllureRestAssured())
                .contentType("application/json")
                .body(body)
                .when()
                .post("/api/v1/courier");
    }

    @Step("Отправить запрос на авторизацию курьера")
    public Response login(String login, String password) {
        Map<String, String> body = new HashMap<>();
        if (login != null) body.put("login", login);
        if (password != null) body.put("password", password);

        return given()
                .baseUri(ApiConfig.BASE_URL)
                .filter(new AllureRestAssured())
                .contentType("application/json")
                .body(body)
                .when()
                .post("/api/v1/courier/login");
    }

    @Step("Удалить курьера с id {courierId}")
    public Response delete(int courierId) {
        return given()
                .baseUri(ApiConfig.BASE_URL)
                .filter(new AllureRestAssured())
                .pathParam("id", courierId)
                .when()
                .delete("/api/v1/courier/{id}");
    }
}
