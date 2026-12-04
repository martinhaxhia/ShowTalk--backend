package com.viatech.showTalk.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

class SecurityErrorHandlerTest {

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
    private final SecurityErrorHandler handler = new SecurityErrorHandler(objectMapper);

    @Test
    void shouldWriteUnauthorizedJson() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/users/me");
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.unauthorized(request, response);

        assertError(response, 401, "Unauthorized", "Authentication required or token invalid", "/api/users/me");
    }

    @Test
    void shouldWriteForbiddenJson() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/programs");
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.forbidden(request, response);

        assertError(response, 403, "Forbidden", "Access denied", "/api/programs");
    }

    private void assertError(MockHttpServletResponse response, int status, String error,
                             String message, String path) throws Exception {
        assertEquals(status, response.getStatus());
        assertEquals("application/json", response.getContentType());
        JsonNode body = objectMapper.readTree(response.getContentAsString());
        assertEquals(5, body.size());
        assertTrue(body.hasNonNull("timestamp"));
        assertEquals(status, body.get("status").asInt());
        assertEquals(error, body.get("error").asText());
        assertEquals(message, body.get("message").asText());
        assertEquals(path, body.get("path").asText());
    }
}
