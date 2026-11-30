package ru.praktikum.scooter;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;

import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_CONFLICT;
import static org.apache.http.HttpStatus.SC_CREATED;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

@Feature("Курьер")
@Story("Создание курьера")
public class CourierCreateTest {

    private final CourierClient client = new CourierClient();
    private String login;
    private final String password = TestData.COURIER_PASSWORD;
    private boolean courierCreated;

    @After
    @Step("Удалить тестового курьера после выполнения теста")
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

    @Step("Создать курьера")
    private void createCourier() {
        Response createResponse = client.create(
                new CourierModel(login, password, TestData.COURIER_FIRST_NAME)
        );

        courierCreated = createResponse.statusCode() == SC_CREATED;

        createResponse.then()
                .statusCode(SC_CREATED)
                .body("ok", is(true));
    }

    @Test
    @Description("Курьер успешно создаётся с заполненными обязательными полями")
    public void courierCanBeCreated() {
        login = TestData.uniqueLogin();
        createCourier();
    }

    @Test
    @Description("Повторная регистрация логина отклоняется")
    public void duplicateCourierLoginIsRejected() {
        login = TestData.uniqueLogin();
        createCourier();

        client.create(new CourierModel(
                login,
                TestData.COURIER_PASSWORD,
                TestData.COURIER_FIRST_NAME
        ))
                .then()
                .statusCode(SC_CONFLICT)
                .body("message", is("Этот логин уже используется. Попробуйте другой."));
    }

    @Test
    @Description("Создание без логина отклоняется")
    public void createWithoutLoginIsRejected() {
        client.create(new CourierModel(
                null,
                TestData.COURIER_PASSWORD,
                TestData.COURIER_FIRST_NAME
        ))
                .then()
                .statusCode(SC_BAD_REQUEST)
                .body("message", is("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @Description("Создание без пароля отклоняется")
    public void createWithoutPasswordIsRejected() {
        client.create(new CourierModel(
                TestData.uniqueLogin(),
                null,
                TestData.COURIER_FIRST_NAME
        ))
                .then()
                .statusCode(SC_BAD_REQUEST)
                .body("message", is("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @Description("Создание с пустым объектом отклоняется")
    public void createWithoutAnyFieldsIsRejected() {
        client.create(new CourierModel(null, null, null))
                .then()
                .statusCode(SC_BAD_REQUEST)
                .body("message", is("Недостаточно данных для создания учетной записи"));
    }
}
