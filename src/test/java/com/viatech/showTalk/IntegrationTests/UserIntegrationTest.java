package com.viatech.showTalk.IntegrationTests;

import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

class UserIntegrationTest extends BaseIntegrationTest {

    @Test
    void shouldGetOwnProfile() {
        given()
                .header("Authorization", "Bearer " + userAToken)
                .when()
                .get("/api/users/me")
                .then()
                .statusCode(200)
                .body("id", equalTo(userAId.intValue()))
                .body("username", equalTo(userA.getUsername()))
                .body("email", equalTo(userA.getEmail()))
                .body("role", equalTo("USER"))
                .body("$", not(hasKey("password")))
                .body("$", not(hasKey("passwordHash")));
    }

    @Test
    void shouldGetModeratorProfile() {
        given()
                .header("Authorization", "Bearer " + moderatorAToken)
                .when()
                .get("/api/users/me")
                .then()
                .statusCode(200)
                .body("id", equalTo(moderatorAId.intValue()))
                .body("role", equalTo("MODERATOR"));
    }

    @Test
    void shouldGetAdminProfile() {
        given()
                .header("Authorization", "Bearer " + adminToken)
                .when()
                .get("/api/users/me")
                .then()
                .statusCode(200)
                .body("email", equalTo(admin.getEmail()))
                .body("role", equalTo("ADMIN"));
    }

    @Test
    void shouldRejectRequestWithoutAToken() {
        given()
                .when()
                .get("/api/users/me")
                .then()
                .statusCode(401);
    }

    @Test
    void shouldRejectInvalidToken() {
        given()
                .header("Authorization", "Bearer invalid-token")
                .when()
                .get("/api/users/me")
                .then()
                .statusCode(401);
    }
}
