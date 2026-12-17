package com.gntcyouthbe.acceptance.support.api;

import static io.restassured.RestAssured.given;

import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.springframework.stereotype.Component;

// 다른 사이트의 브라우저가 보내는 것처럼 Origin 헤더를 붙여 부른다
@Component
public class CorsApi {

    public ExtractableResponse<Response> get(String origin, String path) {
        return givenFrom(origin)
                .when().get(path)
                .then().extract();
    }

    public ExtractableResponse<Response> get(String origin, String path, String authToken) {
        return givenFrom(origin)
                .header("Authorization", "Bearer " + authToken)
                .when().get(path)
                .then().extract();
    }

    public ExtractableResponse<Response> post(String origin, String path) {
        return givenFrom(origin)
                .when().post(path)
                .then().extract();
    }

    // 브라우저가 본 요청을 보내기 전에 보내도 되는지 묻는 사전 요청
    public ExtractableResponse<Response> preflight(String origin, String path, String method, String requestHeader) {
        return givenFrom(origin)
                .header("Access-Control-Request-Method", method)
                .header("Access-Control-Request-Headers", requestHeader)
                .when().options(path)
                .then().extract();
    }

    private RequestSpecification givenFrom(String origin) {
        return given().header("Origin", origin);
    }
}
