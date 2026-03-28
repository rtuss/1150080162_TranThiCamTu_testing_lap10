package com.example;

import com.example.base.ApiBaseTest;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.*;

public class GetUserTest extends ApiBaseTest {

    // ✅ Test 1
    @Test
    public void testGetUsersPage1() {

        Response response = given()
                .spec(requestSpec)
                .when()
                .get("/api/users?page=1");

        response.prettyPrint();

        Assert.assertEquals(response.getStatusCode(), 200);

        int page = response.jsonPath().getInt("page");
        int totalPages = response.jsonPath().getInt("total_pages");
        int size = response.jsonPath().getList("data").size();

        Assert.assertEquals(page, 1);
        Assert.assertTrue(totalPages > 0);
        Assert.assertTrue(size >= 1);
    }

    // ✅ Test 2
    @Test
    public void testGetUsersPage2() {

        Response response = given()
                .spec(requestSpec)
                .when()
                .get("/api/users?page=2");

        response.prettyPrint();

        Assert.assertEquals(response.getStatusCode(), 200);

        int page = response.jsonPath().getInt("page");
        Assert.assertEquals(page, 2);

        // kiểm tra mỗi user có field
        Assert.assertNotNull(response.jsonPath().get("data[0].id"));
        Assert.assertNotNull(response.jsonPath().get("data[0].email"));
        Assert.assertNotNull(response.jsonPath().get("data[0].first_name"));
        Assert.assertNotNull(response.jsonPath().get("data[0].last_name"));
        Assert.assertNotNull(response.jsonPath().get("data[0].avatar"));
    }

    // ✅ Test 3
    @Test
    public void testGetUserById() {

        Response response = given()
                .spec(requestSpec)
                .when()
                .get("/api/users/3");

        response.prettyPrint();

        Assert.assertEquals(response.getStatusCode(), 200);

        int id = response.jsonPath().getInt("data.id");
        String email = response.jsonPath().getString("data.email");
        String firstName = response.jsonPath().getString("data.first_name");

        Assert.assertEquals(id, 3);
        Assert.assertTrue(email.contains("@reqres.in"));
        Assert.assertNotNull(firstName);
    }

    // ✅ Test 4
    @Test
    public void testUserNotFound() {

        Response response = given()
                .spec(requestSpec)
                .when()
                .get("/api/users/9999");

        response.prettyPrint();

        Assert.assertEquals(response.getStatusCode(), 404);
    }
}