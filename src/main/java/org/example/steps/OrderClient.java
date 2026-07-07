package org.example.steps;

import org.example.data.ApiConstants;
import org.example.model.Order;
import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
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

    //ручка отмену заказа по его track-номеру
    @Step("Отправка PUT-запроса на отмену заказа по его track-номеру")
    public Response cancel(int trackId) {
        return given()
                .filter(new AllureRestAssured())
                .queryParam("track", trackId)
                .put(ApiConstants.ORDERS_PATH + "/cancel");
    }
}

