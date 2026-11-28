package org.example;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.Before;
import org.junit.Test;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;

import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.CoreMatchers.notNullValue;

public class GetOrdersTest extends BaseUtils {
    private OrderApi orderApi;

    @Before
    public void setUp() {
        orderApi = new OrderApi();
    }

    @DisplayName("Тест на получение списка заказов")
    @Description("Проверяю, что в тело ответа возвращается список заказов")
    @Test
    //проверяю что ответ приходит и есть тело ответа
    public void ordersList() {
        Response response = orderApi.getOrders();
        response.then().assertThat()
                .statusCode(SC_OK)
                .body("orders", notNullValue());
    }

}
