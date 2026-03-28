package com.example.base;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.testng.annotations.BeforeClass;

import static org.hamcrest.Matchers.lessThan;

public class ApiBaseTest {

    protected String API_KEY = "reqres_e1b70eae3121468ea6a557795729a7e2";

    protected RequestSpecification requestSpec;
    protected ResponseSpecification responseSpec;

    @BeforeClass
    public void setup() {

        // ✅ Base URL
        RestAssured.baseURI = "https://reqres.in";

        // ✅ RequestSpec (dùng cho cả bài 1 & 2)
        requestSpec = new RequestSpecBuilder()
                .addHeader("Content-Type", "application/json")
                .addHeader("x-api-key", API_KEY)
                .log(LogDetail.ALL) // 🔥 logging request
                .build();

        // ✅ ResponseSpec
        responseSpec = new ResponseSpecBuilder()
                .expectResponseTime(lessThan(3000L))
                .log(LogDetail.ALL) // 🔥 logging response
                .build();
    }
}