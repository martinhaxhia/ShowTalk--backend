package com.viatech.showTalk.IntegrationTests;

import com.viatech.showTalk.DTO.LoginRequest;
import com.viatech.showTalk.TestcontainersConfiguration;
import com.viatech.showTalk.entites.*;
import com.viatech.showTalk.repositories.*;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.time.Instant;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.isEmptyOrNullString;

@ActiveProfiles("test")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
public abstract class BaseIntegrationTest {

    protected static final String PASSWORD = "ShowTalk123!";

    @LocalServerPort
    protected int port;

    @Autowired
    protected UserRepository userRepository;
    @Autowired
    protected ProgramRepository programRepository;
    @Autowired
    protected CommentRepository commentRepository;
    @Autowired
    protected LikeRepository likeRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    protected User admin;
    protected User userA;
    protected User userB;
    protected User moderatorA;
    protected User moderatorB;
    protected Program programA;
    protected Program programB;
    protected Comment commentA;
    protected Comment commentB;
    protected Like likeA;
    protected Like likeB;

    protected Long userAId;
    protected Long userBId;
    protected Long moderatorAId;
    protected Long moderatorBId;
    protected Long programAId;
    protected Long programBId;
    protected Long commentAId;
    protected Long commentBId;
    protected Long likeAId;
    protected Long likeBId;

    protected String adminToken;
    protected String userAToken;
    protected String userBToken;
    protected String moderatorAToken;
    protected String moderatorBToken;

    private String passwordHash;

    @BeforeEach
    void baseSetUp() {
        RestAssured.port = port;

        // Each test starts with fresh data in the test container.
        likeRepository.deleteAll();
        commentRepository.deleteAll();
        programRepository.deleteAll();
        userRepository.deleteAll();

        passwordHash = passwordEncoder.encode(PASSWORD);
        createUsers();
        createPrograms();
        createCommentsAndLikes();
        createTokens();
    }

    // USERS
    private void createUsers() {
        admin = saveUser("admin", "admin@test.com", Role.ADMIN);
        userA = saveUser("User A", "userA@test.com", Role.USER);
        userB = saveUser("User B", "userB@test.com", Role.USER);
        moderatorA = saveUser("Moderator A", "moderatorA@test.com", Role.MODERATOR);
        moderatorB = saveUser("Moderator B", "moderatorB@test.com", Role.MODERATOR);

        userAId = userA.getId();
        userBId = userB.getId();
        moderatorAId = moderatorA.getId();
        moderatorBId = moderatorB.getId();
    }

    private User saveUser(String username, String email, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordHash);
        user.setRole(role);
        return userRepository.save(user);
    }

    // PROGRAMS
    private void createPrograms() {
        Instant now = Instant.now();
        programA = saveProgram("Program A", now.minusSeconds(3600), now.plusSeconds(3600), moderatorA);
        programB = saveProgram("Program B", now.minusSeconds(3600), now.plusSeconds(3600), moderatorB);
        programAId = programA.getId();
        programBId = programB.getId();
    }

    protected Program saveProgram(String title, Instant startTime, Instant endTime, User moderator) {
        Program program = new Program();
        program.setTitle(title);
        program.setDescription("Program Description");
        program.setCategory(Category.REALITY);
        program.setImageUrl("https://example.com/program.jpg");
        program.setStartTime(startTime);
        program.setEndTime(endTime);
        program.setModerator(moderator);
        return programRepository.save(program);
    }

    // COMMENTS AND LIKES
    private void createCommentsAndLikes() {
        Instant now = Instant.now();
        commentA = saveComment("Comment A", programA, userA, now.minusSeconds(120));
        commentB = saveComment("Comment B", programB, userB, now.minusSeconds(60));
        commentAId = commentA.getId();
        commentBId = commentB.getId();

        likeA = saveLike(commentA, userB);
        likeB = saveLike(commentB, userA);
        likeAId = likeA.getId();
        likeBId = likeB.getId();
    }

    protected Comment saveComment(String text, Program program, User author, Instant createdAt) {
        Comment comment = new Comment();
        comment.setText(text);
        comment.setProgram(program);
        comment.setAuthor(author);
        comment.setCreatedAt(createdAt);
        return commentRepository.save(comment);
    }

    protected Like saveLike(Comment comment, User user) {
        Like like = new Like();
        like.setComment(comment);
        like.setUser(user);
        like.setCreatedAt(Instant.now());
        return likeRepository.save(like);
    }

    // TOKENS: use the real login endpoint, just like the frontend.
    private void createTokens() {
        adminToken = getToken(admin.getEmail(), PASSWORD);
        userAToken = getToken(userA.getEmail(), PASSWORD);
        userBToken = getToken(userB.getEmail(), PASSWORD);
        moderatorAToken = getToken(moderatorA.getEmail(), PASSWORD);
        moderatorBToken = getToken(moderatorB.getEmail(), PASSWORD);
    }

    protected String getToken(String email, String password) {
        return given()
                .contentType("application/json")
                .body(new LoginRequest(email, password))
                .when()
                .post("/api/auth/login")
                .then()
                .statusCode(200)
                .body("accessToken", not(isEmptyOrNullString()))
                .extract().jsonPath().getString("accessToken");
    }
}
