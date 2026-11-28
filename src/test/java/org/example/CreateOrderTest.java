package org.example;

import io.restassured.response.Response;
import org.example.pojo.Order;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.List;

import static org.apache.http.HttpStatus.SC_CREATED;
import static org.hamcrest.CoreMatchers.notNullValue;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;

@RunWith(Parameterized.class)
public class CreateOrderTest extends BaseUtils {
    List<String> colours;
    private OrderApi orderApi;
    // конструктор класса со списком цветов
    public CreateOrderTest(List<String> colours) {
        this.colours = colours;
    }

@Parameterized.Parameters(name = "Цвет самоката: {0}")
// использую параметризацию, все 4 варианта сочетания цветов
public static Object[][] getColourScooter() {
    return new Object[][] {
            { List.of("BLACK") },
            { List.of("GREY") },
            { List.of( "BLACK", "GREY") },
            { List.of() },
    };
    }

    @Before
    public void setUp() {
        orderApi = new OrderApi();
    }

    @DisplayName("Возможно создать заказ")
    @Description("Тест проверяет возможность создать заказ с выбором любых сочетаний цветов самоката (4 проверки); тело ответа" +
            " содержит track")
    @Test
    // проверяю что заказ создался и тело ответа содержит track
    public void createOrder() {
        Order order = new Order(colours);
        Response response = orderApi.create(order);
        response.then().assertThat()
                .statusCode(SC_CREATED)
                .body("track", notNullValue());
    }


}
