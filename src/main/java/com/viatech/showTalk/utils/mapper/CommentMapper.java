package com.viatech.showTalk.utils.mapper;

import com.viatech.showTalk.DTO.CommentResponse;
import com.viatech.showTalk.entites.Comment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;


@Mapper(componentModel = "spring")
public interface CommentMapper {

    @Mapping(target = "programId", source = "program.id")
    @Mapping(target = "author", source = "author.id")
    CommentResponse commentToCommentResponse(Comment comment);

}
