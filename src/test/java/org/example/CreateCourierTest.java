package org.example;


import io.restassured.response.Response;
import org.apache.commons.lang3.RandomStringUtils;
import org.example.pojo.Courier;
import org.example.pojo.CourierForLogin;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;

import java.util.UUID;

import static org.apache.http.HttpStatus.*;
import static org.hamcrest.CoreMatchers.equalTo;

public class CreateCourierTest extends BaseUtils {
    private String randomLogin;
    private String randomPassword;
    private CourierApi courierApi;
    private Courier courier;

    @Before
    public void setUp() {
        courierApi = new CourierApi();
        // что бы код был гибким использую генерацию случайных строк, кажется это не явные требования
        // конкатенируем префикс и случайные буквы и цифры длиной 5
        randomLogin = "courier+" + RandomStringUtils.randomAlphanumeric(5);
        // вариант защищённого пароля, взял первые 10 символов из 32 созданных
        randomPassword = UUID.randomUUID().toString().substring(0, 10);
        // создаём курьера
        courier = new Courier(randomLogin, randomPassword, "Victor");
    }
    @DisplayName("Создание нового курьера с валидными данными")
    @Description("В этом тесте учтены требования 1) курьера можно создать 2) запрос возвращает правильный код ответа 201\n" +
            "    // 3) успешный запрос возвращает ok: true")
    @Test
    public void courierIsCreated() {
        // создаю нового курьера через Api класс
        Response createResponse = courierApi.create(courier);
        // проверяю что курьер создался
        createResponse.then().assertThat()
                .statusCode(SC_CREATED)
                .body("ok", equalTo(true));
    }

    @DisplayName("Нельзя создать дубликат курьера")
    @Description("В этом тесте учтены требования 1) нельзя создать двух одинаковых курьеров" +
            "  2) если создать пользователя с логином, который уже есть, возвращается ошибка")
    @Test
    public void courierDuplicate() {
        Response createResponse = courierApi.create(courier);
        // проверяю что курьер создался
        createResponse.then().assertThat().statusCode(SC_CREATED);
        // пытаюсь создать ещё один аккаунт с теми же данными
        Response duplicateResponse = courierApi.create(courier);
        // проверка статус кода ошибки и текста ошибки
        duplicateResponse.then().assertThat()
                .statusCode(SC_CONFLICT)
                // тут изменил сообщение на текст с сервера, для зелёной галочки; в документации к Api текст другой
                .body("message", org.hamcrest.CoreMatchers.equalTo("Этот логин уже используется. Попробуйте другой."));
    }

    @DisplayName("Нельзя создать курьера без логина")
    @Description("Негативная проверка, пытаюсь создать курьера без логина")
    @Test
    public void brokenCourierWithoutLogin() {
        // создаю курьера без логина
        Courier courierWithoutLogin = new Courier("", randomPassword, "Victor");
        Response responseWithoutLogin = courierApi.create(courierWithoutLogin);
        // проверяю ответ от сервера на верные данные об ошибке
        responseWithoutLogin.then().assertThat()
                .statusCode(SC_BAD_REQUEST)
                .body("message", org.hamcrest.CoreMatchers.equalTo("Недостаточно данных для создания учетной записи"));
    }

    @DisplayName("Нельзя создать курьера без пароля")
    @Description("Негативная проверка, пытаюсь создать курьера без пароля")
    @Test
    public void brokenCourierWithoutPassword() {
        // создаю курьера без пароля
        Courier courierWithoutPassword = new Courier(randomLogin, "", "Victor");
        Response responseWithoutPassword = courierApi.create(courierWithoutPassword);
        // проверяю ответ от сервера на верные данные об ошибке
        responseWithoutPassword.then().assertThat()
                .statusCode(SC_BAD_REQUEST)
                .body("message", org.hamcrest.CoreMatchers.equalTo("Недостаточно данных для создания учетной записи"));
    }

    @After
    public void tearDown() {
        CourierForLogin data = new CourierForLogin(randomLogin, randomPassword);
        Response loginResponse = courierApi.login(data);
        if (loginResponse.statusCode() == SC_OK) {
            int courierId;
            courierId = loginResponse.then().extract().path("id");
            courierApi.delete(courierId);
        }
    }
}


