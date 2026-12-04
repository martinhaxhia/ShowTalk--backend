package com.viatech.showTalk.IntegrationTests;

import com.viatech.showTalk.DTO.CommentRequest;
import com.viatech.showTalk.entites.Comment;
import com.viatech.showTalk.entites.Program;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

class CommentIntegrationTest extends BaseIntegrationTest {

    @Test
    void shouldPostCommentOnLiveProgram() {
        CommentRequest request = new CommentRequest("Great program!", "https://example.com/comment.jpg");

        int id = given()
                .header("Authorization", "Bearer " + userAToken)
                .contentType("application/json")
                .body(request)
                .when()
                .post("/api/programs/" + programAId + "/comments")
                .then()
                .statusCode(201)
                .body("text", equalTo("Great program!"))
                .body("imageUrl", equalTo(request.imageUrl()))
                .body("author", equalTo(userAId.intValue()))
                .body("authorUsername", equalTo(userA.getUsername()))
                .body("programId", equalTo(programAId.intValue()))
                .body("likeCount", equalTo(0))
                .body("createdAt", notNullValue())
                .extract().jsonPath().getInt("id");

        assertTrue(commentRepository.existsById((long) id));
    }

    @Test
    void shouldRejectPostWithoutAToken() {
        given()
                .contentType("application/json")
                .body(new CommentRequest("Hello", null))
                .when()
                .post("/api/programs/" + programAId + "/comments")
                .then()
                .statusCode(401);

        assertEquals(2, commentRepository.count());
    }

    @Test
    void shouldRejectBlankComment() {
        given()
                .header("Authorization", "Bearer " + userAToken)
                .contentType("application/json")
                .body(new CommentRequest(" ", null))
                .when()
                .post("/api/programs/" + programAId + "/comments")
                .then()
                .statusCode(400)
                .body("fieldErrors.text", not(empty()));
    }

    @Test
    void shouldRejectCommentLongerThan300Characters() {
        given()
                .header("Authorization", "Bearer " + userAToken)
                .contentType("application/json")
                .body(new CommentRequest("a".repeat(301), null))
                .when()
                .post("/api/programs/" + programAId + "/comments")
                .then()
                .statusCode(400)
                .body("fieldErrors.text", not(empty()));
    }

    @Test
    void shouldAcceptCommentWithExactly300Characters() {
        String text = "a".repeat(300);

        given()
                .header("Authorization", "Bearer " + userAToken)
                .contentType("application/json")
                .body(new CommentRequest(text, null))
                .when()
                .post("/api/programs/" + programAId + "/comments")
                .then()
                .statusCode(201)
                .body("text", equalTo(text));
    }

    @Test
    void shouldRejectCommentOnUpcomingProgram() {
        Instant now = Instant.now();
        Program upcoming = saveProgram("Upcoming", now.plusSeconds(3600), now.plusSeconds(7200), moderatorA);

        given()
                .header("Authorization", "Bearer " + userAToken)
                .contentType("application/json")
                .body(new CommentRequest("Too early", null))
                .when()
                .post("/api/programs/" + upcoming.getId() + "/comments")
                .then()
                .statusCode(409)
                .body("message", equalTo("This program is not live"));

        assertEquals(2, commentRepository.count());
    }

    @Test
    void shouldRejectCommentOnArchivedProgram() {
        Instant now = Instant.now();
        Program archived = saveProgram("Archived", now.minusSeconds(7200), now.minusSeconds(3600), moderatorA);

        given()
                .header("Authorization", "Bearer " + userAToken)
                .contentType("application/json")
                .body(new CommentRequest("Too late", null))
                .when()
                .post("/api/programs/" + archived.getId() + "/comments")
                .then()
                .statusCode(409);

        assertEquals(2, commentRepository.count());
    }

    @Test
    void shouldReturnNotFoundWhenPostingToMissingProgram() {
        given()
                .header("Authorization", "Bearer " + userAToken)
                .contentType("application/json")
                .body(new CommentRequest("Hello", null))
                .when()
                .post("/api/programs/" + Long.MAX_VALUE + "/comments")
                .then()
                .statusCode(404);
    }

    @Test
    void shouldGetOnlyThisProgramsCommentsWithAuthorAndLikeCount() {
        saveLike(commentA, moderatorA);

        given()
                .when()
                .get("/api/programs/" + programAId + "/comments")
                .then()
                .statusCode(200)
                .body("content", hasSize(1))
                .body("totalElements", equalTo(1))
                .body("content[0].id", equalTo(commentAId.intValue()))
                .body("content[0].authorUsername", equalTo(userA.getUsername()))
                .body("content[0].likeCount", equalTo(2));
    }

    @Test
    void shouldIncludeCommentsWithoutLikesAndPaginateNewestFirst() {
        Comment newest = saveComment("Newest comment", programA, userB, Instant.now());

        given()
                .queryParam("page", 0)
                .queryParam("size", 1)
                .queryParam("sort", "createdAt,desc")
                .when()
                .get("/api/programs/" + programAId + "/comments")
                .then()
                .statusCode(200)
                .body("content", hasSize(1))
                .body("totalElements", equalTo(2))
                .body("content[0].id", equalTo(newest.getId().intValue()))
                .body("content[0].likeCount", equalTo(0));

        given()
                .queryParam("page", 1)
                .queryParam("size", 1)
                .queryParam("sort", "createdAt,desc")
                .when()
                .get("/api/programs/" + programAId + "/comments")
                .then()
                .statusCode(200)
                .body("content[0].id", equalTo(commentAId.intValue()));
    }

    @Test
    void shouldReturnEmptyPageWhenProgramHasNoComments() {
        Instant now = Instant.now();
        Program empty = saveProgram("Empty Program", now.minusSeconds(3600), now.plusSeconds(3600), moderatorA);

        given()
                .when()
                .get("/api/programs/" + empty.getId() + "/comments")
                .then()
                .statusCode(200)
                .body("content", empty())
                .body("totalElements", equalTo(0));
    }

    @Test
    void shouldReturnNotFoundWhenListingCommentsOfMissingProgram() {
        given()
                .when()
                .get("/api/programs/" + Long.MAX_VALUE + "/comments")
                .then()
                .statusCode(404);
    }

    @Test
    void shouldDeleteOwnCommentAndItsLikes() {
        given()
                .header("Authorization", "Bearer " + userAToken)
                .when()
                .delete("/api/programs/" + programAId + "/comments/" + commentAId)
                .then()
                .statusCode(204);

        assertFalse(commentRepository.existsById(commentAId));
        assertFalse(likeRepository.existsById(likeAId));
        assertTrue(commentRepository.existsById(commentBId));
        assertTrue(likeRepository.existsById(likeBId));
    }

    @Test
    void shouldAllowModeratorToDeleteCommentInOwnProgram() {
        given()
                .header("Authorization", "Bearer " + moderatorAToken)
                .when()
                .delete("/api/programs/" + programAId + "/comments/" + commentAId)
                .then()
                .statusCode(204);

        assertFalse(commentRepository.existsById(commentAId));
    }

    @Test
    void shouldRejectDeletingAnotherUsersComment() {
        // The service returns 404 when the current user cannot delete this comment.
        given()
                .header("Authorization", "Bearer " + userBToken)
                .when()
                .delete("/api/programs/" + programAId + "/comments/" + commentAId)
                .then()
                .statusCode(404);

        assertTrue(commentRepository.existsById(commentAId));
        assertTrue(likeRepository.existsById(likeAId));
    }

    @Test
    void shouldRejectModeratorDeletingCommentInAnotherProgram() {
        given()
                .header("Authorization", "Bearer " + moderatorBToken)
                .when()
                .delete("/api/programs/" + programAId + "/comments/" + commentAId)
                .then()
                .statusCode(404);

        assertTrue(commentRepository.existsById(commentAId));
    }

    @Test
    void shouldRejectCommentIdFromAnotherProgram() {
        given()
                .header("Authorization", "Bearer " + userAToken)
                .when()
                .delete("/api/programs/" + programBId + "/comments/" + commentAId)
                .then()
                .statusCode(404);

        assertTrue(commentRepository.existsById(commentAId));
    }

    @Test
    void shouldReturnNotFoundWhenDeletingMissingComment() {
        given()
                .header("Authorization", "Bearer " + userAToken)
                .when()
                .delete("/api/programs/" + programAId + "/comments/" + Long.MAX_VALUE)
                .then()
                .statusCode(404);
    }

    @Test
    void shouldRejectDeleteWithoutAToken() {
        given()
                .when()
                .delete("/api/programs/" + programAId + "/comments/" + commentAId)
                .then()
                .statusCode(401);

        assertTrue(commentRepository.existsById(commentAId));
    }
}
