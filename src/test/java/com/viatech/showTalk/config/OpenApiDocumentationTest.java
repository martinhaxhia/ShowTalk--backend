package com.viatech.showTalk.config;

import com.viatech.showTalk.repositories.CommentRepository;
import com.viatech.showTalk.repositories.LikeRepository;
import com.viatech.showTalk.repositories.ProgramRepository;
import com.viatech.showTalk.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Generate the real API document without needing a database for this documentation check.
@SpringBootTest(properties = {
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration,"
                + "org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration",
        "app.security.jwt.key-dir=./target/test-jwt-keys",
        "app.security.jwt.generate-if-missing=true"
})
@AutoConfigureMockMvc
class OpenApiDocumentationTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private UserRepository userRepository;
    @MockitoBean
    private ProgramRepository programRepository;
    @MockitoBean
    private CommentRepository commentRepository;
    @MockitoBean
    private LikeRepository likeRepository;

    @Test
    void shouldDocumentLikeResponsesAndBearerAuthentication() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/comments/{commentId}/likes'].post.responses['201']").exists())
                .andExpect(jsonPath("$.paths['/api/comments/{commentId}/likes'].post.responses['201'].content['*/*'].schema.$ref")
                        .value("#/components/schemas/LikeResponse"))
                .andExpect(jsonPath("$.paths['/api/comments/{commentId}/likes'].post.responses['204'].content").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/comments/{commentId}/likes'].post.responses['401']").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/comments/{commentId}/likes'].post.security[0].bearerAuth").isArray())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.paths['/api/programs'].get.security").doesNotExist());
    }

    @Test
    void shouldKeepExamplesWithoutCustomErrorDocumentation() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.schemas.CommentRequest.properties.text.example").value("Great episode!"))
                .andExpect(jsonPath("$.components.schemas.CommentResponse.properties.authorUsername.example").value("viewer"))
                .andExpect(jsonPath("$.components.schemas.LikeResponse.properties.authorId.example").value(3))
                .andExpect(jsonPath("$.components.schemas.ProgramRequest.properties.title.example").value("Evening Show"))
                .andExpect(jsonPath("$.components.schemas.ApiError").doesNotExist())
                .andExpect(jsonPath("$.components.responses").doesNotExist());
    }
}
