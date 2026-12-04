package com.viatech.showTalk.DTO;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(

        @NotBlank(message = "Email cannot be empty")
        @Email(message = "Email must be valid") @Schema(example = "viewer@example.com") String email,
        @NotBlank(message = "Password cannot be empty") @Schema(example = "LocalDemo123!") String password
) {}