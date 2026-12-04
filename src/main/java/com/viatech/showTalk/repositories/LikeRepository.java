package com.viatech.showTalk.repositories;

import com.viatech.showTalk.entites.Comment;
import com.viatech.showTalk.entites.Like;
import com.viatech.showTalk.entites.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LikeRepository extends JpaRepository<Like, Long> {


    long countByComment(Comment comment);


    boolean existsByIdAndUser_Id(Long id, Long userId);

    boolean existsByCommentIdAndUser_Id(Long commentId, Long userId);

    List<Like> findAllByComment_Id(Long commentId);

    boolean existsByIdAndUser_IdAndComment_Id(Long id, Long userId, Long commentId);

    Like findAllByComment_IdAndUser_Id(Long commentId, Long userId);
}
