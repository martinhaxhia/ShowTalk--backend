package com.viatech.showTalk.repositories;

import com.viatech.showTalk.entites.Comment;
import com.viatech.showTalk.entites.Program;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByProgram(Program program);

    Page<Comment> findAllByProgram(Program program, Pageable pageable);

    Page<Comment> findAllByProgramOrderByCreatedAtDesc(Program program, Pageable pageable);

    boolean existsByIdAndAuthor_Id(Long id, Long authorId);

    boolean existsByIdAndProgram_Id(Long id, Long programId);

    boolean existsByIdAndProgram_IdAndAuthor_Id(Long id, Long programId, Long authorId);
}
