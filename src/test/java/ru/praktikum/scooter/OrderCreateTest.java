package ru.praktikum.scooter;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Step;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.Collection;

import static org.apache.http.HttpStatus.SC_CREATED;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

@RunWith(Parameterized.class)
@Feature("Заказы")
@Story("Создание заказа с разными цветами")
public class OrderCreateTest {

    @Parameterized.Parameters(name = "Цвет самоката: {0}")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
                {"BLACK"},
                {"GREY"},
                {"BLACK,GREY"},
                {""},
                {null}
        });
    }

    private final String color;
    private final OrderClient client = new OrderClient();
    private Integer track;

    public OrderCreateTest(String color) {
        this.color = color;
    }

    @After
    @Step("Отменить созданный заказ после выполнения теста")
    public void tearDown() {
        if (track != null) {
            client.cancel(track)
                    .then()
                    .statusCode(SC_OK)
                    .body("ok", is(true));
        }
    }

    @Test
    @Description("Заказ создаётся для указанного варианта цвета, ответ содержит track")
    public void orderCanBeCreatedWithColorVariant() {
        Response response = client.create(color);
        if (response.statusCode() == SC_CREATED) {
            track = response.path("track");
        }

        response.then()
                .statusCode(SC_CREATED)
                .body("track", notNullValue());
    }
}
