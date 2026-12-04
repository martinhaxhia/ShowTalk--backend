package com.viatech.showTalk.DTO;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(

        @NotBlank @Size(min = 3, max = 30) @Schema(example = "viewer") String username,
        @NotBlank(message = "Email cannot be empty")
        @Email(message = "Email must be valid") @Schema(example = "viewer@example.com") String email,
        @NotBlank @Size(min = 8, max = 50) @Schema(example = "LocalDemo123!") String password
) {}//Every DTO needs id