package com.viatech.showTalk.service;

import com.viatech.showTalk.DTO.CommentRequest;
import com.viatech.showTalk.DTO.CommentResponse;
import com.viatech.showTalk.entites.*;
import com.viatech.showTalk.exceptions.ProgramIsNotLiveException;
import com.viatech.showTalk.exceptions.ProgramNotFoundException;
import com.viatech.showTalk.exceptions.UserNotFoundException;
import com.viatech.showTalk.repositories.CommentRepository;
import com.viatech.showTalk.repositories.ProgramRepository;
import com.viatech.showTalk.repositories.UserRepository;
import com.viatech.showTalk.utils.mapper.CommentMapper;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class CommentService {


    private final CommentRepository commentRepository;
    private final ProgramRepository programRepository;
    private final UserRepository userRepository;
    private final CommentMapper commentMapper;

    public CommentService(CommentRepository commentRepository, ProgramRepository programRepository, UserRepository userRepository, CommentMapper commentMapper) {
        this.commentRepository = commentRepository;
        this.programRepository = programRepository;
        this.userRepository = userRepository;
        this.commentMapper = commentMapper;
    }

    @Transactional
    public CommentResponse postComment(CommentRequest request, Long userId, Long programId) {
        Program program = programRepository.findById(programId)
                .orElseThrow(() -> new ProgramNotFoundException("Program not found"));

        if (program.getStatus() != Status.LIVE) {
            throw new ProgramIsNotLiveException("This program is not live");
        }

        User author = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("You need to login first"));

        Comment comment = new Comment();
        comment.setProgram(program);
        comment.setAuthor(author);
        comment.setText(request.text());
        comment.setImageUrl(request.imageUrl());
        comment.setCreatedAt(Instant.now());
        commentRepository.save(comment);

        return commentMapper.commentToCommentResponse(comment);
    }


    @Transactional
    public Page<CommentResponse> getComments(Long programId , Pageable pageable ) {

        if(!programRepository.findById(programId).isPresent()) {
            throw new ProgramNotFoundException("Program not found");
        }
        Program program = programRepository.findById(programId).get();

       Page<Comment> comments = commentRepository.findAllByProgramOrderByCreatedAtDesc(program, pageable);


        List<CommentResponse> responses = new ArrayList<>();
        for (Comment comment : comments) {
            responses.add(commentMapper.commentToCommentResponse(comment));
        }

        return new PageImpl<>(
                responses,
                pageable,
                comments.getTotalElements()
                );

    }


    @Transactional
    public void deleteComment(Long commentId, Long programId , Long userId) {

       if(!programRepository.existsById(programId)) {
           throw new ProgramNotFoundException("Program not found");
       }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("You need to login first"));


        if(!commentRepository.existsByIdAndProgram_Id(commentId, programId)) {
            throw new ProgramNotFoundException("the comment you want to del is not part of this program");
        }

        boolean isModerator = user.getRole().equals(Role.MODERATOR);
        boolean canDeleteComment = isModerator
                ? programRepository.existsByIdAndModerator_Id(commentId, userId)
                : commentRepository.existsByIdAndProgram_Id(commentId, programId);

           if(!canDeleteComment) {
              throw new ProgramNotFoundException("the comment you want to del is not part of this program");
           }

           commentRepository.deleteById(commentId);


    }



}
