package com.viatech.showTalk.IntegrationTests;

import com.viatech.showTalk.DTO.LoginRequest;
import com.viatech.showTalk.DTO.RegisterRequest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthenticationIntegrationTest extends BaseIntegrationTest {

    @Test
    void shouldRegisterWithoutAToken() {
        RegisterRequest request = new RegisterRequest("new-user", "new@test.com", PASSWORD);

        String token = given()
                .contentType("application/json")
                .body(request)
                .when()
                .post("/api/auth/register")
                .then()
                .statusCode(200)
                .body("user.username", equalTo("new-user"))
                .body("user.email", equalTo("new@test.com"))
                .body("user.role", equalTo("USER"))
                .body("accessToken", not(isEmptyOrNullString()))
                .extract().jsonPath().getString("accessToken");

        assertTrue(userRepository.findByEmail("new@test.com").isPresent());

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/api/users/me")
                .then()
                .statusCode(200)
                .body("email", equalTo("new@test.com"));
    }

    @Test
    void shouldRejectDuplicateEmail() {
        RegisterRequest request = new RegisterRequest("new-user", userA.getEmail(), PASSWORD);

        given()
                .contentType("application/json")
                .body(request)
                .when()
                .post("/api/auth/register")
                .then()
                .statusCode(409)
                .body("message", equalTo("Email already registered"));
    }

    @Test
    void shouldRejectDuplicateUsername() {
        RegisterRequest request = new RegisterRequest(userA.getUsername(), "new@test.com", PASSWORD);

        given()
                .contentType("application/json")
                .body(request)
                .when()
                .post("/api/auth/register")
                .then()
                .statusCode(409)
                .body("message", equalTo("Username already registered"));
    }

    @Test
    void shouldRejectInvalidRegistrationEmail() {
        RegisterRequest request = new RegisterRequest("new-user", "invalid-email", PASSWORD);

        given()
                .contentType("application/json")
                .body(request)
                .when()
                .post("/api/auth/register")
                .then()
                .statusCode(400)
                .body("fieldErrors.email", not(empty()));
    }

    @Test
    void shouldRejectShortPassword() {
        RegisterRequest request = new RegisterRequest("new-user", "new@test.com", "short");

        given()
                .contentType("application/json")
                .body(request)
                .when()
                .post("/api/auth/register")
                .then()
                .statusCode(400)
                .body("fieldErrors.password", not(empty()));
    }

    @Test
    void shouldLoginSuccessfully() {
        LoginRequest request = new LoginRequest(userA.getEmail(), PASSWORD);

        given()
                .contentType("application/json")
                .body(request)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .body("accessToken", not(isEmptyOrNullString()))
                .body("user.id", equalTo(userAId.intValue()))
                .body("user.role", equalTo("USER"));
    }

    @Test
    void shouldRejectWrongPassword() {
        LoginRequest request = new LoginRequest(userA.getEmail(), "WrongPassword123!");

        given()
                .contentType("application/json")
                .body(request)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(401);
    }

    @Test
    void shouldRejectUnknownEmail() {
        LoginRequest request = new LoginRequest("unknown@test.com", PASSWORD);

        given()
                .contentType("application/json")
                .body(request)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(401);
    }

    @Test
    void shouldRejectBlankLoginPassword() {
        LoginRequest request = new LoginRequest(userA.getEmail(), "");

        given()
                .contentType("application/json")
                .body(request)
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(400)
                .body("fieldErrors.password", not(empty()));
    }
}
