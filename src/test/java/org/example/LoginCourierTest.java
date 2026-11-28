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
import static org.hamcrest.CoreMatchers.notNullValue;

public class LoginCourierTest extends BaseUtils {
    private String randomLogin;
    private String randomPassword;
    private CourierApi courierApi;
    private Courier courier;
    private int courierId;

    @Before
    public void setUp() {
        courierApi = new CourierApi();
        randomLogin = "courier+" + RandomStringUtils.randomAlphanumeric(5);
        randomPassword = UUID.randomUUID().toString().substring(0, 10);
        courier = new Courier(randomLogin, randomPassword, "Victor");
        // создаём курьера перед тестом
        courierApi.create(courier).then().statusCode(SC_CREATED);
    }

    @DisplayName("Есть возможность авторизоваться")
    @Description("Позитивный кейс, проверяем 1) курьер может авторизоваться 2) успешный запрос возвращает id")
    @Test
    public void courierLoginOk() {
        // авторизация
        CourierForLogin data = new CourierForLogin(randomLogin, randomPassword);
        Response loginResponse = courierApi.login(data);
        // проверяю ответ от сервера
        loginResponse.then().assertThat()
                .statusCode(SC_OK)
                .body("id", notNullValue());
    }

    @DisplayName("Невозможно авторизоваться с неверным или несуществующим логином")
    @Description("Негативный сценарий, проверяем 1) система вернёт ошибку, если неправильно указать логин" +
            " 2) если авторизоваться под несуществующим пользователем, запрос возвращает ошибку")
    @Test
    public void invalidLogin() {
        // пытаюсь зайти под ошибочным логином
        CourierForLogin data = new CourierForLogin(randomLogin + "error", randomPassword);
        Response loginResponse = courierApi.login(data);
        // проверяю ответ от сервера на соответствие требованиям
        loginResponse.then().assertThat()
                .statusCode(SC_NOT_FOUND)
                .body("message", org.hamcrest.CoreMatchers.equalTo("Учетная запись не найдена"));
    }

    @DisplayName("Проверка обязательности полей для входа")
    @Description("Негативный сценарий, проверяем 1) для авторизации нужно передать все обязательные поля" +
            " 2) если какого-то поля нет, запрос возвращает ошибку")
    @Test
    public void emptyLogin() {
        // пытаюсь зайти с пустым логином
        CourierForLogin data = new CourierForLogin("", randomPassword);
        Response loginResponse = courierApi.login(data);
        // проверяю ответ от сервера на соответствие требованиям
        loginResponse.then().assertThat()
                .statusCode(SC_BAD_REQUEST)
                .body("message", org.hamcrest.CoreMatchers.equalTo("Недостаточно данных для входа"));
    }

    @DisplayName("Попытка входа с неправильным паролем")
    @Description("Система возвращает ошибку, если неправильно указать пароль")
    @Test
    public void invalidPassword() {
        // пытаюсь зайти с ошибочным паролем
        CourierForLogin data = new CourierForLogin(randomLogin, randomPassword + "error");
        Response loginResponse = courierApi.login(data);
        // проверяю ответ от сервера на соответствие требованиям
        loginResponse.then().assertThat()
                .statusCode(SC_NOT_FOUND)
                .body("message", org.hamcrest.CoreMatchers.equalTo("Учетная запись не найдена"));
    }

    @DisplayName("Попытка входа с пустым паролем")
    @Description("Система возвращает ошибку, если пароль будет пустым")
    @Test
    public void emptyPassword() {
        // пытаюсь зайти с пустым паролем
        CourierForLogin data = new CourierForLogin(randomLogin, "");
        Response loginResponse = courierApi.login(data);
        // проверяю ответ от сервера на соответствие требованиям
        loginResponse.then().assertThat()
                .statusCode(SC_BAD_REQUEST)
                .body("message", org.hamcrest.CoreMatchers.equalTo("Недостаточно данных для входа"));
    }

    @After
    public void tearDown() {
        CourierForLogin data = new CourierForLogin(randomLogin, randomPassword);
        Response loginResponse = courierApi.login(data);
        if (loginResponse.statusCode() == SC_OK) {
            int courierId = loginResponse.then().extract().path("id");
            courierApi.delete(courierId);
        }
    }
}
