package ru.praktikum.scooter;

import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public class CourierClient {

    @Step("Отправить запрос на создание курьера")
    public Response create(CourierModel courier) {
        return given()
                .baseUri(ApiConfig.BASE_URL)
                .filter(new AllureRestAssured())
                .contentType("application/json")
                .body(courier)
                .when()
                .post("/api/v1/courier");
    }

    @Step("Отправить запрос на авторизацию курьера")
    public Response login(CourierModel courier) {
        return given()
                .baseUri(ApiConfig.BASE_URL)
                .filter(new AllureRestAssured())
                .contentType("application/json")
                .body(courier)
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
