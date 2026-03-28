package com.example;

import com.example.base.ApiBaseTest;
import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.testng.Assert.*;

public class PerformanceTest extends ApiBaseTest {

    // =============================
    // 🚀 DATA PROVIDER
    // =============================
    @DataProvider(name = "apiSLA")
    public Object[][] apiSLA() {
        return new Object[][]{
                {"GET", "/api/users?page=1", 2000},
                {"GET", "/api/users/2", 1500},
                {"POST", "/api/users", 3000},
                {"POST", "/api/login", 2000},
                {"DELETE", "/api/users/2", 1000}
        };
    }

    // =============================
    // 🚀 TEST SLA
    // =============================
    @Test(dataProvider = "apiSLA")
    public void testSLA(String method, String endpoint, int maxMs) {

        Response response;

        // body cho POST
        Map<String, String> body = new HashMap<>();
        body.put("name", "Tu");
        body.put("job", "Tester");

        long start = System.currentTimeMillis();

        switch (method) {
            case "GET":
                response = given().spec(requestSpec)
                        .when().get(endpoint);
                break;

            case "POST":
                if (endpoint.contains("login")) {
                    body.clear();
                    body.put("email", "eve.holt@reqres.in");
                    body.put("password", "cityslicka");
                }

                response = given().spec(requestSpec)
                        .body(body)
                        .when().post(endpoint);
                break;

            case "DELETE":
                response = given().spec(requestSpec)
                        .when().delete(endpoint);
                break;

            default:
                throw new RuntimeException("Method not supported");
        }

        long time = System.currentTimeMillis() - start;

        System.out.println(method + " " + endpoint + " -> " + time + " ms");

        // ✅ SLA check : Kiểm tra response time
        assertTrue(time < maxMs, "SLA FAIL: " + time + "ms");

        // =============================
        // ✅ ASSERT BỔ SUNG
        // =============================
        if (endpoint.contains("/users?page=1")) {
            assertTrue(response.jsonPath().getList("data").size() >= 1);
        }

        if (endpoint.contains("/users/2") && method.equals("GET")) {
            assertEquals(response.jsonPath().getInt("data.id"), 2);
        }

        if (endpoint.equals("/api/users") && method.equals("POST")) {
            assertEquals(response.getStatusCode(), 201);
            assertNotNull(response.jsonPath().get("id"));
        }

        if (endpoint.contains("/login")) {
            assertEquals(response.getStatusCode(), 200);
            assertNotNull(response.jsonPath().get("token"));
        }

        if (method.equals("DELETE")) {
            assertEquals(response.getStatusCode(), 204);
        }
    }


    // Test MONITORING : Giả lập 10 request GET /api/users?page=1 liên tiếp và kiểm tra thời gian
    @Test
public void testPerformanceMonitoring() {

    int runs = 10;
    long total = 0;
    long min = Long.MAX_VALUE;
    long max = Long.MIN_VALUE;

    for (int i = 0; i < runs; i++) {

        long start = System.currentTimeMillis();

        given()
                .spec(requestSpec)
        .when()
                .get("/api/users?page=1")
        .then()
                .statusCode(200);

        long time = System.currentTimeMillis() - start;

        total += time;
        min = Math.min(min, time);
        max = Math.max(max, time);

        System.out.println("Run " + (i + 1) + ": " + time + " ms");
    }

    System.out.println("AVG: " + (total / runs) + " ms");
    System.out.println("MIN: " + min + " ms");
    System.out.println("MAX: " + max + " ms");
}
}