package com.viatech.showTalk.DTO;

import io.swagger.v3.oas.annotations.media.Schema;

import com.viatech.showTalk.entites.Category;
import com.viatech.showTalk.entites.Status;

import java.time.Instant;
public record ProgramResponse(
        @Schema(example = "10") Long id,
        @Schema(example = "Evening Show") String title,
        @Schema(example = "REALITY") Category category,
        @Schema(example = "A live discussion program.") String description,
        @Schema(example = "2026-12-04T18:00:00Z") Instant startTime,
        @Schema(example = "2026-12-04T19:00:00Z") Instant endTime,
        @Schema(example = "UPCOMING") Status status,
        @Schema(example = "https://example.com/program.jpg") String imageUrl,
        @Schema(example = "2") Long moderatorId,
        @Schema(example = "moderator") String moderatorUsername
) {}