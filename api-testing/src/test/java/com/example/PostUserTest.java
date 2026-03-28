package com.example;

import com.example.base.ApiBaseTest;
import com.example.model.CreateUserRequest;
import com.example.model.UserResponse;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.*;

public class PostUserTest extends ApiBaseTest {

    // 👉 dùng API key thật của bạn
    private final String API_KEY = "reqres_e1b70eae3121468ea6a557795729a7e2";

    @Test
    public void testCreateUserWithPOJO() {

        CreateUserRequest request = new CreateUserRequest("Tu", "Tester");

        Response response = given()
                .header("Content-type", "application/json")
                .header("x-api-key", API_KEY)
                .body(request)
                .when()
                .post("/api/users"); // 👉 dùng baseURI

        response.prettyPrint();

        Assert.assertEquals(response.getStatusCode(), 201);

        // 👉 POJO mapping
        UserResponse user = response.as(UserResponse.class);

        Assert.assertEquals(user.getName(), "Tu");
        Assert.assertEquals(user.getJob(), "Tester");
        Assert.assertNotNull(user.getCreatedAt());

        String id = user.getId();
        System.out.println("Created ID: " + id);
    }

    @Test
    public void testChainAPI() {

        CreateUserRequest request = new CreateUserRequest("Tu", "Tester");

        // 👉 POST
        Response postResponse = given()
                .header("Content-type", "application/json")
                .header("x-api-key", API_KEY)
                .body(request)
                .when()
                .post("/api/users");

        postResponse.prettyPrint();

        String id = postResponse.jsonPath().getString("id");
        System.out.println("ID vừa tạo: " + id);

        Assert.assertNotNull(id); // 👉 tránh null

        // 👉 GET (ReqRes không lưu user thật → dùng id=2 để test)
        Response getResponse = given()
                .header("x-api-key", API_KEY)
                .when()
                .get("/api/users/2");

        getResponse.prettyPrint();

        System.out.println("Status GET: " + getResponse.getStatusCode());

        Assert.assertEquals(getResponse.getStatusCode(), 200);
    }

    @Test
    public void testUpdateUserPUT() {

        CreateUserRequest request = new CreateUserRequest("Tu", "Developer");

        Response response = given()
                .header("Content-type", "application/json")
                .header("x-api-key", API_KEY)
                .body(request)
                .when()
                .put("/api/users/2");

        response.prettyPrint();

        Assert.assertEquals(response.getStatusCode(), 200);

        String job = response.jsonPath().getString("job");
        String updatedAt = response.jsonPath().getString("updatedAt");

        Assert.assertEquals(job, "Developer");
        Assert.assertNotNull(updatedAt);
    }

    @Test
    public void testUpdateUserPATCH() {

        // 👉 vẫn OK dùng String JSON
        String body = "{ \"job\": \"Tester\" }";

        Response response = given()
                .header("Content-type", "application/json")
                .header("x-api-key", API_KEY)
                .body(body)
                .when()
                .patch("/api/users/2");

        response.prettyPrint();

        Assert.assertEquals(response.getStatusCode(), 200);

        String job = response.jsonPath().getString("job");
        Assert.assertEquals(job, "Tester");
    }

    @Test
    public void testDeleteUser() {

        Response response = given()
                .header("x-api-key", API_KEY)
                .when()
                .delete("/api/users/2");

        System.out.println("Status DELETE: " + response.getStatusCode());

        Assert.assertEquals(response.getStatusCode(), 204);
    }
}