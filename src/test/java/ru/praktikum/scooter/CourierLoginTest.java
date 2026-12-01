package ru.praktikum.scooter;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_CREATED;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

@Feature("Курьер")
@Story("Авторизация курьера")
public class CourierLoginTest {

    private final CourierClient client = new CourierClient();
    private String login;
    private final String password = TestData.COURIER_PASSWORD;
    private boolean courierCreated;

    @Before
    @Step("Подготовить тестового курьера для проверки авторизации")
    public void setUp() {
        login = TestData.uniqueLogin();

        Response createResponse = client.create(new CourierModel(
                login,
                password,
                TestData.COURIER_FIRST_NAME
        ));

        courierCreated = createResponse.statusCode() == SC_CREATED;

        createResponse.then()
                .statusCode(SC_CREATED)
                .body("ok", is(true));
    }

    @After
    @Step("Удалить тестового курьера после проверки авторизации")
    public void tearDown() {
        if (!courierCreated) {
            return;
        }

        Response loginResponse = client.login(new CourierModel(login, password, null));
        if (loginResponse.statusCode() == SC_OK) {
            Integer courierId = loginResponse.path("id");
            if (courierId != null) {
                client.delete(courierId)
                        .then()
                        .statusCode(SC_OK)
                        .body("ok", is(true));
            }
        }
    }

    @Test
    @Description("Авторизация с корректными данными возвращает id")
    public void courierCanLogin() {
        client.login(new CourierModel(login, password, null))
                .then()
                .statusCode(SC_OK)
                .body("id", notNullValue());
    }

    @Test
    @Description("Авторизация с неверным паролем отклоняется")
    public void wrongPasswordIsRejected() {
        client.login(new CourierModel(login, TestData.WRONG_COURIER_PASSWORD, null))
                .then()
                .statusCode(SC_NOT_FOUND)
                .body("message", is("Учетная запись не найдена"));
    }

    @Test
    @Description("Авторизация с несуществующим логином отклоняется")
    public void unknownCourierIsRejected() {
        client.login(new CourierModel(TestData.uniqueLogin(), password, null))
                .then()
                .statusCode(SC_NOT_FOUND)
                .body("message", is("Учетная запись не найдена"));
    }

    @Test
    @Description("Авторизация без логина отклоняется")
    public void loginWithoutLoginIsRejected() {
        client.login(new CourierModel(null, password, null))
                .then()
                .statusCode(SC_BAD_REQUEST)
                .body("message", is("Недостаточно данных для входа"));
    }

    @Test
    @Description("Авторизация без пароля должна быть отклонена с кодом 400")
    public void loginWithoutPasswordIsRejected() {
        client.login(new CourierModel(login, null, null))
                .then()
                .statusCode(SC_BAD_REQUEST)
                .body("message", is("Недостаточно данных для входа"));
    }
}
