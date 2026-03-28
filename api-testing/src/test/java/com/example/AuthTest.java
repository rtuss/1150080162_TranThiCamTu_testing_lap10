package com.example;

import com.example.base.ApiBaseTest;
import io.restassured.response.ValidatableResponse;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class AuthTest extends ApiBaseTest {

    // =============================
    // ✅ TEST LOGIN SUCCESS
    // =============================
    @Test
    public void testLoginSuccess() {

        Map<String, String> body = new HashMap<>();
        body.put("email", "eve.holt@reqres.in");
        body.put("password", "cityslicka");

        given()
                .spec(requestSpec)
                .body(body)
        .when()
                .post("/api/login")
        .then()
                .statusCode(200)
                .body("token", notNullValue());
    }

    // =============================
    // ❌ MISSING PASSWORD
    // =============================
    @Test
    public void testLoginMissingPassword() {

        Map<String, String> body = new HashMap<>();
        body.put("email", "eve.holt@reqres.in");

        given()
                .spec(requestSpec)
                .body(body)
        .when()
                .post("/api/login")
        .then()
                .statusCode(400)
                .body("error", equalTo("Missing password"));
    }

    // =============================
    // ❌ MISSING EMAIL
    // =============================
    @Test
    public void testLoginMissingEmail() {

        Map<String, String> body = new HashMap<>();
        body.put("password", "cityslicka");

        given()
                .spec(requestSpec)
                .body(body)
        .when()
                .post("/api/login")
        .then()
                .statusCode(400)
                .body("error", equalTo("Missing email or username"));
    }

    // =============================
    // 🚀 DATA PROVIDER
    // =============================
    @DataProvider(name = "loginScenarios")
    public Object[][] loginScenarios() {
        return new Object[][]{
                {"eve.holt@reqres.in", "cityslicka", 200, null},
                {"eve.holt@reqres.in", "", 400, "Missing password"},
                {"", "cityslicka", 400, "Missing email or username"},
                {"notexist@reqres.in", "wrongpass", 400, "user not found"},
                {"invalid-email", "pass123", 400, "user not found"}
        };
    }

    // =============================
    // 🚀 TEST DATA-DRIVEN
    // =============================
    @Test(dataProvider = "loginScenarios")
    public void testLoginScenarios(String email,
                                   String password,
                                   int expectedStatus,
                                   String expectedError) {

        Map<String, String> body = new HashMap<>();

        if (!email.isEmpty()) body.put("email", email);
        if (!password.isEmpty()) body.put("password", password);

        ValidatableResponse response =
                given()
                        .spec(requestSpec)
                        .body(body)
                .when()
                        .post("/api/login")
                .then()
                        .statusCode(expectedStatus);

        // nếu có error thì check
        if (expectedError != null) {
            response.body("error", containsString(expectedError));
        }
    }
}