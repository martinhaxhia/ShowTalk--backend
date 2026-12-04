package com.viatech.showTalk.IntegrationTests;

import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

class LikeIntegrationTest extends BaseIntegrationTest {

    @Test
    void shouldLikeComment() {
        given()
                .header("Authorization", "Bearer " + userAToken)
                .when()
                .post("/api/comments/{id}/likes", commentAId)
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("authorId", equalTo(userAId.intValue()))
                .body("commentId", equalTo(commentAId.intValue()))
                .body("createdAt", notNullValue());

        assertTrue(likeRepository.existsByCommentIdAndUser_Id(commentAId, userAId));
        assertEquals(2, likeRepository.countByComment(commentA));
    }

    @Test
    void shouldUnlikeOnlyTheCurrentUsersLike() {
        // Both users like this comment. User B must only remove their own like.
        saveLike(commentA, userA);

        given()
                .header("Authorization", "Bearer " + userBToken)
                .when()
                .post("/api/comments/{id}/likes", commentAId)
                .then()
                .statusCode(204)
                .body(isEmptyString());

        assertFalse(likeRepository.existsById(likeAId));
        assertTrue(likeRepository.existsByCommentIdAndUser_Id(commentAId, userAId));
        assertTrue(likeRepository.existsById(likeBId));
        assertEquals(1, likeRepository.countByComment(commentA));
    }

    @Test
    void shouldToggleLikeUnlikeAndLikeAgain() {
        given().header("Authorization", "Bearer " + userAToken)
                .when().post("/api/comments/{id}/likes", commentAId)
                .then().statusCode(201);

        given().header("Authorization", "Bearer " + userAToken)
                .when().post("/api/comments/{id}/likes", commentAId)
                .then().statusCode(204).body(isEmptyString());

        assertFalse(likeRepository.existsByCommentIdAndUser_Id(commentAId, userAId));

        given().header("Authorization", "Bearer " + userAToken)
                .when().post("/api/comments/{id}/likes", commentAId)
                .then().statusCode(201);

        assertEquals(2, likeRepository.countByComment(commentA));
    }

    @Test
    void shouldReturnNotFoundForMissingComment() {
        long countBefore = likeRepository.count();

        given().header("Authorization", "Bearer " + userAToken)
                .when().post("/api/comments/{id}/likes", Long.MAX_VALUE)
                .then().statusCode(404)
                .contentType("application/json")
                .body("status", equalTo(404))
                .body("error", equalTo("Not Found"))
                .body("message", equalTo("comment not found"))
                .body("timestamp", notNullValue())
                .body("path", equalTo("/api/comments/" + Long.MAX_VALUE + "/likes"));

        assertEquals(countBefore, likeRepository.count());
    }

    @Test
    void shouldRejectLikeWithoutToken() {
        long countBefore = likeRepository.count();

        given().when().post("/api/comments/{id}/likes", commentAId)
                .then().statusCode(401)
                .contentType("application/json")
                .body("status", equalTo(401))
                .body("error", equalTo("Unauthorized"))
                .body("timestamp", notNullValue())
                .body("message", equalTo("Authentication required or token invalid"))
                .body("path", equalTo("/api/comments/" + commentAId + "/likes"));

        assertEquals(countBefore, likeRepository.count());
    }

    @Test
    void shouldRejectInvalidTokenWithoutRemovingLike() {
        given().header("Authorization", "Bearer invalid-token")
                .when().post("/api/comments/{id}/likes", commentAId)
                .then().statusCode(401)
                .contentType("application/json")
                .body("status", equalTo(401))
                .body("error", equalTo("Unauthorized"))
                .body("timestamp", notNullValue())
                .body("message", equalTo("Authentication required or token invalid"))
                .body("path", equalTo("/api/comments/" + commentAId + "/likes"));

        assertTrue(likeRepository.existsById(likeAId));
    }
}
