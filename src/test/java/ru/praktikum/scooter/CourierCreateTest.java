package ru.praktikum.scooter;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.isEmptyOrNullString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;

@Feature("Курьер")
@Story("Создание курьера")
public class CourierCreateTest {

    private final CourierClient client = new CourierClient();
    private String login;
    private final String password = TestData.COURIER_PASSWORD;
    private boolean courierCreated;
    private Integer courierId;

    @After
    @Step("Удалить тестового курьера после выполнения теста")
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

    @Step("Создать курьера и сохранить его id для последующей очистки")
    private void createCourierAndRememberId() {
        Response createResponse = client.create(login, password, TestData.COURIER_FIRST_NAME);
        courierCreated = createResponse.statusCode() == 201;
        createResponse.then()
                .statusCode(201)
                .body("ok", is(true));

        Response loginResponse = client.login(login, password);
        if (loginResponse.statusCode() == 200) {
            courierId = loginResponse.path("id");
        }
        loginResponse.then()
                .statusCode(200)
                .body("id", notNullValue());
    }

    @Test
    @Description("Курьер успешно создаётся с заполненными обязательными полями")
    public void courierCanBeCreated() {
        login = TestData.uniqueLogin();
        createCourierAndRememberId();
    }

    @Test
    @Description("Повторная регистрация логина отклоняется")
    public void duplicateCourierLoginIsRejected() {
        login = TestData.uniqueLogin();
        createCourierAndRememberId();

        client.create(login, TestData.COURIER_PASSWORD, TestData.COURIER_FIRST_NAME)
                .then()
                .statusCode(409)
                .body("message", not(isEmptyOrNullString()));
    }

    @Test
    @Description("Создание без логина отклоняется")
    public void createWithoutLoginIsRejected() {
        client.create(null, TestData.COURIER_PASSWORD, TestData.COURIER_FIRST_NAME)
                .then()
                .statusCode(400)
                .body("message", not(isEmptyOrNullString()));
    }

    @Test
    @Description("Создание без пароля отклоняется")
    public void createWithoutPasswordIsRejected() {
        client.create(TestData.uniqueLogin(), null, TestData.COURIER_FIRST_NAME)
                .then()
                .statusCode(400)
                .body("message", not(isEmptyOrNullString()));
    }

    @Test
    @Description("Создание с пустым объектом отклоняется")
    public void createWithoutAnyFieldsIsRejected() {
        client.create(null, null, null)
                .then()
                .statusCode(400)
                .body("message", not(isEmptyOrNullString()));
    }
}
