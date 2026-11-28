package ru.praktikum.scooter;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.isEmptyOrNullString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;

@Feature("Курьер")
@Story("Авторизация курьера")
public class CourierLoginTest {

    private final CourierClient client = new CourierClient();
    private String login;
    private final String password = TestData.COURIER_PASSWORD;
    private boolean courierCreated;
    private Integer courierId;

    @Before
    @Step("Подготовить тестового курьера для проверки авторизации")
    public void setUp() {
        login = TestData.uniqueLogin();

        Response createResponse = client.create(
                login,
                password,
                TestData.COURIER_FIRST_NAME
        );

        courierCreated = createResponse.statusCode() == 201;

        createResponse.then()
                .log().all()
                .statusCode(201)
                .body("ok", is(true));}

    @After
    @Step("Удалить тестового курьера после проверки авторизации")
    public void tearDown() {
        if (!courierCreated) return;

        if (courierId == null) {
            Response loginResponse = client.login(login, password);
            if (loginResponse.statusCode() == 200) {
                courierId = loginResponse.path("id");
            }
        }

        if (courierId != null) {
            client.delete(courierId)
                    .then()
                    .statusCode(200)
                    .body("ok", is(true));
        }
    }

    @Test
    @Description("Авторизация с корректными данными возвращает id")
    public void courierCanLogin() {
        client.login(login, password)
                .then()
                .statusCode(200)
                .body("id", notNullValue());
    }

    @Test
    @Description("Авторизация с неверным паролем отклоняется")
    public void wrongPasswordIsRejected() {
        client.login(login, TestData.WRONG_COURIER_PASSWORD)
                .then()
                .statusCode(404)
                .body("message", not(isEmptyOrNullString()));
    }

    @Test
    @Description("Авторизация с несуществующим логином отклоняется")
    public void unknownCourierIsRejected() {
        client.login(TestData.uniqueLogin(), password)
                .then()
                .statusCode(404)
                .body("message", not(isEmptyOrNullString()));
    }

    @Test
    @Description("Авторизация без логина отклоняется")
    public void loginWithoutLoginIsRejected() {
        client.login(null, password)
                .then()
                .statusCode(400)
                .body("message", not(isEmptyOrNullString()));
    }

    @Test
    @Description("Авторизация без пароля должна быть отклонена с кодом 400")
    public void loginWithoutPasswordIsRejected() {
        client.login(login, null)
                .then()
                .statusCode(400)
                .body("message", not(isEmptyOrNullString()));
    }
}
