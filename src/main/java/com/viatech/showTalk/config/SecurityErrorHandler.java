package com.viatech.showTalk.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.viatech.showTalk.exceptions.ApiErrorBody;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;

@Component
public class SecurityErrorHandler {

    private final ObjectMapper objectMapper;

    public SecurityErrorHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    // 401: the user has no token, or the token is invalid.
    public void unauthorized(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setStatus(401);
        response.setContentType("application/json");

        Map<String, Object> body = ApiErrorBody.buildBody(
                HttpStatus.UNAUTHORIZED,
                "Authentication required or token invalid",
                request.getRequestURI()
        );

        objectMapper.writeValue(response.getOutputStream(), body);
    }

    // 403: the user is logged in, but does not have permission.
    public void forbidden(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setStatus(403);
        response.setContentType("application/json");

        Map<String, Object> body = ApiErrorBody.buildBody(
                HttpStatus.FORBIDDEN,
                "Access denied",
                request.getRequestURI()
        );

        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
