package org.example.steps;

import org.example.data.ApiConstants;
import org.example.model.Courier;
import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import static io.restassured.RestAssured.given;

public class CourierClient {

    public CourierClient() {
        RestAssured.baseURI = ApiConstants.BASE_URL;
    }

    @Step("Отправка POST-запроса на создание курьера")
    public Response create(Courier courier) {
        return given()
                .filter(new AllureRestAssured())
                .header("Content-type", "application/json")
                .body(courier)
                .post(ApiConstants.COURIER_PATH);
    }

    @Step("Отправка POST-запроса на авторизацию курьера")
    public Response login(Courier courier) {
        return given()
                .filter(new AllureRestAssured())
                .header("Content-type", "application/json")
                .body(courier)
                .post(ApiConstants.LOGIN_PATH);
    }

    @Step("Отправка DELETE-запроса на удаление курьера по ID: {id}")
    public Response delete(int id) {
        return given()
                .filter(new AllureRestAssured())
                .delete(ApiConstants.COURIER_PATH + "/" + id);
    }
}

