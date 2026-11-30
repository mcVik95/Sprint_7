package ru.praktikum.scooter;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.Test;

import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;

@Feature("Заказы")
@Story("Получение списка заказов")
public class OrderListTest {

    private final OrderClient client = new OrderClient();

    @Test
    @Description("Эндпоинт возвращает список заказов")
    public void ordersListIsReturned() {
        Response response = client.getOrders(10, 0);
        response.then()
                .statusCode(SC_OK)
                .body("orders", notNullValue())
                .body("orders", instanceOf(java.util.List.class));
    }
}
