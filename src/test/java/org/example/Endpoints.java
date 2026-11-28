package org.example;

public class Endpoints {
    public static final String BASE_URL = "https://qa-scooter.praktikum-services.ru";
    // ручки курьера
    public static final String CREATE_COURIER = "/api/v1/courier";
    public static final String LOGIN_COURIER = "/api/v1/courier/login";
    public static final String DELETE_COURIER = "/api/v1/courier/";
    // ручки для заказа; эндпоинт одинаковый, но методы разные
    public static final String CREATE_ORDER = "/api/v1/orders";
    public static final String ORDER_LIST = "/api/v1/orders";
}
