package com.viatech.showTalk.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record CommentRequest(
        @NotBlank @Size(min = 1, max = 300) String text,
         String imageUrl


) {
}
