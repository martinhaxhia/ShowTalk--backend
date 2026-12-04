package com.viatech.showTalk.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import com.viatech.showTalk.DTO.LikeResponse;
import com.viatech.showTalk.service.CommentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/comments")
public class LikeController {

    private final CommentService likeService;

    public LikeController(CommentService likeService) {
        this.likeService = likeService;
    }


    @Operation(summary = "Toggle a like on a comment")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponse(responseCode = "201", description = "Like created; call again to remove it")
    @ApiResponse(responseCode = "204", description = "Like removed; no response body", content = @Content)
    @PostMapping("/{commentId}/likes")
    public ResponseEntity<LikeResponse> likeComment(@AuthenticationPrincipal Jwt jwt, @PathVariable  Long commentId) {

        LikeResponse response = likeService.likeComment(commentId, jwt.getClaim("userId"));
        if (response == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(response);



    }







}
