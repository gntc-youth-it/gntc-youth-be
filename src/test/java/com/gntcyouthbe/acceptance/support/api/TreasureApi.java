package com.gntcyouthbe.acceptance.support.api;

import static io.restassured.RestAssured.given;

import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.springframework.stereotype.Component;

@Component
public class TreasureApi {

    public ExtractableResponse<Response> getStatus() {
        return given()
                .when().get("/treasure")
                .then().extract();
    }

    public ExtractableResponse<Response> draw() {
        return given()
                .when().post("/treasure/draw")
                .then().extract();
    }

    public ExtractableResponse<Response> getBox(String authToken) {
        return givenAuth(authToken)
                .when().get("/admin/treasure")
                .then().extract();
    }

    public ExtractableResponse<Response> getBoxWithoutAuth() {
        return given()
                .when().get("/admin/treasure")
                .then().extract();
    }

    public ExtractableResponse<Response> refill(String authToken, String body) {
        return givenAuth(authToken)
                .body(body)
                .when().put("/admin/treasure")
                .then().extract();
    }

    private RequestSpecification givenAuth(String authToken) {
        return given()
                .contentType("application/json")
                .header("Authorization", "Bearer " + authToken);
    }
}
