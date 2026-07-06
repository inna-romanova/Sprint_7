package org.example.steps;

import org.example.data.ApiConstants;
import org.example.model.Order;
import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import static io.restassured.RestAssured.given;

public class OrderClient {


    @Step("Отправка POST-запроса на создание нового заказа")
    public Response create(Order order) {
        return given()
                .filter(new AllureRestAssured())
                .header("Content-type", "application/json")
                .body(order)
                .post(ApiConstants.ORDERS_PATH);
    }

    @Step("Отправка GET-запроса на получение списка всех заказов")
    public Response getList() {
        return given()
                .filter(new AllureRestAssured())
                .get(ApiConstants.ORDERS_PATH);
    }
}

