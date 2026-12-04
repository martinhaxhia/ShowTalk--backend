package com.viatech.showTalk.DTO;

import io.swagger.v3.oas.annotations.media.Schema;

public record RegisterResponse(
        @Schema(example = "3") Long id,
        @Schema(example = "viewer") String username,
        @Schema(example = "viewer@example.com") String email,
        @Schema(example = "USER") String role
) {}