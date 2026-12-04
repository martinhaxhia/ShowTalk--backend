package com.viatech.showTalk.DTO;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

public record CommentResponse(
         @Schema(example = "25") Long id,
         @Schema(example = "Great episode!") String text,
         @Schema(example = "https://example.com/comment.jpg") String imageUrl,
         @Schema(example = "2026-12-04T12:00:00Z") Instant createdAt,
         @Schema(example = "3") Long author,
         @Schema(example = "10") Long programId,
         @Schema(example = "viewer") String authorUsername,
         @Schema(example = "2") long likeCount
) {
}
