package org.example;

import io.restassured.RestAssured;
import org.junit.Before;

// утилитарный класс с адресом ресурса для наследования
public class BaseUtils {
    @Before
    public void baseSetUp() {
        RestAssured.baseURI = Endpoints.BASE_URL;
    }
}
