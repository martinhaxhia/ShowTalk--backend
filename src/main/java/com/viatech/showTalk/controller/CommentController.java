package com.viatech.showTalk.controller;

import com.viatech.showTalk.DTO.CommentRequest;
import com.viatech.showTalk.DTO.CommentResponse;
import com.viatech.showTalk.service.CommentService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")  //So re-organize the design of the apis
public class CommentController {

    private final CommentService commentService;


    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }


    @PostMapping("/programs/{programId}/comments")   //you can add /programs at the top SO in request mapping since it will be used by all the controolers
    public ResponseEntity<CommentResponse> postComment(@PathVariable Long programId , @Valid  @RequestBody CommentRequest request, @AuthenticationPrincipal Jwt jwt) {

        Long userId= jwt.getClaim("userId");

        CommentResponse response =commentService.postComment(request,userId,programId);

        return  ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @GetMapping("/programs/{programId}/comments")
    public ResponseEntity<Page<CommentResponse>> getComments(@PathVariable Long programId, Pageable pageable) {

        Page<CommentResponse> comments = commentService.getComments(programId, pageable);
        return ResponseEntity.status(HttpStatus.OK).body(comments);
    }


    @DeleteMapping("/programs/{programId}/comments/{commentId}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long commentId , @AuthenticationPrincipal Jwt jwt, @PathVariable Long programId) {
        commentService.deleteComment(commentId,programId, jwt.getClaim("userId"));
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }


}
