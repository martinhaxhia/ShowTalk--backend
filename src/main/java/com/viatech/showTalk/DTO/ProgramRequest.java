package com.viatech.showTalk.DTO;

import com.viatech.showTalk.entites.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record ProgramRequest (
        @NotBlank String title,
        @NotNull Category category,
        String description,
        //String imageUrl,
        @NotNull Instant startTime,
        @NotNull Instant endTime
) {}