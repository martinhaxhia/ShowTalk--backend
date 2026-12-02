package com.viatech.showTalk.controller;

import com.viatech.showTalk.DTO.LikeResponse;
import com.viatech.showTalk.service.CommentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
public class LikeController {

    private final CommentService likeService;

    public LikeController(CommentService likeService) {
        this.likeService = likeService;
    }


    @PostMapping("/{commentId}/likes")
    public ResponseEntity<LikeResponse> likeComment(@AuthenticationPrincipal Jwt jwt, @PathVariable  Long commentId) {

        LikeResponse response = likeService.likeComment(commentId, jwt.getClaim("userId"));
        return  ResponseEntity.status(HttpStatus.CREATED).body(response);



    }

    @DeleteMapping("/{commentId}/likes/{id}")
    public void unlikeComment(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id, @PathVariable Long commentId) {
        likeService.unlikeComment(commentId,jwt.getClaim("userId"),id);
    }


    @GetMapping("/{commentId}/likes")
    public ResponseEntity<List<LikeResponse>> getLikes(@AuthenticationPrincipal Jwt jwt, @PathVariable Long commentId) {

        List<LikeResponse> responses = likeService.getLikesPerComment(commentId,jwt.getClaim("userId"));
        return  ResponseEntity.ok(responses);
    }

    @GetMapping("/{commentId}/likes")
    public ResponseEntity<Integer> countLikesPerComment( @PathVariable Long commentId) {

        Integer count = likeService.countLikesPerComment(commentId);
        return  ResponseEntity.ok(count);


    }



}
