package com.viatech.showTalk.DTO;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

public record LikeResponse(
        @Schema(example = "50") Long id,
        @Schema(example = "3", description = "ID of the user who liked the comment") Long authorId,
        @Schema(example = "25") Long commentId,
        @Schema(example = "2026-12-04T12:00:00Z") Instant createdAt
) {
}
