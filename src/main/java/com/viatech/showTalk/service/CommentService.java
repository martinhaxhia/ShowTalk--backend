package com.viatech.showTalk.service;

import com.viatech.showTalk.DTO.CommentRequest;
import com.viatech.showTalk.DTO.CommentResponse;
import com.viatech.showTalk.DTO.LikeResponse;
import com.viatech.showTalk.entites.*;
import com.viatech.showTalk.exceptions.*;
import com.viatech.showTalk.repositories.CommentRepository;
import com.viatech.showTalk.repositories.LikeRepository;
import com.viatech.showTalk.repositories.ProgramRepository;
import com.viatech.showTalk.repositories.UserRepository;
import com.viatech.showTalk.utils.mapper.CommentMapper;
import com.viatech.showTalk.utils.mapper.LikeMapper;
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
    private final LikeRepository likeRepository;
    private final LikeMapper likeMapper;


    public CommentService(CommentRepository commentRepository, ProgramRepository programRepository, UserRepository userRepository, CommentMapper commentMapper, LikeRepository likeRepository, LikeMapper likeMapper) {
        this.commentRepository = commentRepository;
        this.programRepository = programRepository;
        this.userRepository = userRepository;
        this.commentMapper = commentMapper;
        this.likeRepository = likeRepository;
        this.likeMapper = likeMapper;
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
                : commentRepository.existsByIdAndProgram_IdAndAuthor_Id(commentId, programId, userId);

           if(!canDeleteComment) {
              throw new ProgramNotFoundException("the comment you want to delete is not part of this program");
           }

           commentRepository.deleteById(commentId);


    }



    //like service


    @Transactional
    public LikeResponse likeComment(Long commentId, Long userId) {

        //check that comment exists
        if(!commentRepository.existsById(commentId)) {
            throw new CommentNotFoundException("The comment does not exist");
        }
        //check that user is logged in
        if(!userRepository.existsById(userId)) {
            throw new UserNotFoundException("You are not logged in");
        }

        if(likeRepository.existsByCommentIdAndUser_Id(commentId, userId)) {
          return null;

        }

        Comment comment = commentRepository.findById(commentId).get();
        User user = userRepository.findById(userId).get();

        Like like = new Like();
        like.setComment(comment);
        like.setUser(user);
        like.setCreatedAt(Instant.now());

        likeRepository.save(like);

        return likeMapper.likeToResponse(like);



    }

    //Delete one method and you can do one controller and one service for like or dislike


    @Transactional
    public void unlikeComment(Long commentId, Long userId , Long likeId) {

        //check that comment exists
        if(!commentRepository.existsById(commentId)) {
            throw new CommentNotFoundException("The comment does not exist");
        }
        //check that user is logged in
        if(!userRepository.existsById(userId)) {
            throw new UserNotFoundException("You are not logged in");
        }

        if(likeRepository.existsByIdAndUser_IdAndComment_Id(likeId, userId,commentId) ){
            likeRepository.deleteById(likeId);
        }
    }


    @Transactional
    public int countLikesPerComment(Long commentId) {

        Comment comment = commentRepository.findById(commentId).orElse(null);

        if(comment == null) {
            throw new CommentNotFoundException("The comment does not exist");
        }

        return likeRepository.countByComment(comment);   //this one returns long not int



    }

    //list form to see who has liked a comment
    @Transactional
    public List<LikeResponse> getLikesPerComment(Long commentId,Long userId) {

        if(!commentRepository.existsById(commentId)) {
            throw new CommentNotFoundException("The comment does not exist");
        }

        if(!userRepository.existsById(userId)) {
            throw new UserNotFoundException("You are not logged in");
        }

        List<Like> likes = likeRepository.findAllByComment_Id(commentId);

        List<LikeResponse> responses = new ArrayList<>();
        for(Like like : likes) {
            responses.add(likeMapper.likeToResponse(like));
        }

        return responses;

    }




}
