package com.haven.dto;

import com.haven.model.Comment;
import lombok.Data;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class CommentDto {
    private Long id;
    private String body;
    private UserDto author;
    private Long parentId;
    private int likeCount;
    private boolean likedByMe;
    private List<CommentDto> replies;
    private Instant createdAt;

    public static CommentDto from(Comment comment, boolean likedByMe) {
        CommentDto dto = new CommentDto();
        dto.setId(comment.getId());
        dto.setBody(comment.getBody());
        dto.setAuthor(UserDto.from(comment.getAuthor()));
        dto.setParentId(comment.getParent() != null ? comment.getParent().getId() : null);
        dto.setLikeCount(comment.getLikeCount());
        dto.setLikedByMe(likedByMe);
        dto.setCreatedAt(comment.getCreatedAt());
        if (comment.getReplies() != null) {
            dto.setReplies(comment.getReplies().stream()
                    .map(r -> CommentDto.from(r, false))
                    .collect(Collectors.toList()));
        }
        return dto;
    }
}
