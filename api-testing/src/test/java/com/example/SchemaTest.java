package com.example;

import com.example.base.ApiBaseTest;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.*;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

public class SchemaTest extends ApiBaseTest {

    @Test
    public void testUserListSchema() {
        given()
                .spec(requestSpec)
        .when()
                .get("/api/users?page=1")
        .then()
                .body(matchesJsonSchemaInClasspath("schemas/user-list-schema.json"));
    }

    @Test
    public void testUserSchema() {
        given()
                .spec(requestSpec)
        .when()
                .get("/api/users/2")
        .then()
                .body(matchesJsonSchemaInClasspath("schemas/user-schema.json"));
    }

    @Test
    public void testCreateUserSchema() {

        String body = "{ \"name\": \"Tu\", \"job\": \"Tester\" }";

        given()
                .spec(requestSpec)
                .body(body)
        .when()
                .post("/api/users")
        .then()
                .body(matchesJsonSchemaInClasspath("schemas/create-user-schema.json"));
    }
}