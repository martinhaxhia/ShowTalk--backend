package com.viatech.showTalk.DTO;

import io.swagger.v3.oas.annotations.media.Schema;

import com.viatech.showTalk.entites.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record ProgramRequest (
        @NotBlank @Schema(example = "Evening Show") String title,
        @NotNull @Schema(example = "REALITY") Category category,
        @Schema(example = "A live discussion program.") String description,
        @Schema(example = "https://example.com/program.jpg") String imageUrl,
        @NotNull @Schema(example = "2026-12-04T18:00:00Z") Instant startTime,
        @NotNull @Schema(example = "2026-12-04T19:00:00Z") Instant endTime
) {}