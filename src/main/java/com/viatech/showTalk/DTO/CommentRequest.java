package com.viatech.showTalk.DTO;

import io.swagger.v3.oas.annotations.media.Schema;


import jakarta.validation.constraints.NotBlank;

import jakarta.validation.constraints.Size;

public record CommentRequest(
        @NotBlank @Size(min = 1, max = 300)  @Schema(example = "Great episode!") String text,
         @Schema(example = "https://example.com/comment.jpg") String imageUrl


) {
}
