package com.haven.dto;

import com.haven.model.Post;
import lombok.Data;

import java.time.Instant;

@Data
public class PostDto {
    private Long id;
    private String title;
    private String body;
    private UserDto author;
    private int likeCount;
    private int commentCount;
    private boolean likedByMe;
    private Instant createdAt;
    private Instant updatedAt;

    public static PostDto from(Post post, boolean likedByMe) {
        PostDto dto = new PostDto();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setBody(post.getBody());
        dto.setAuthor(UserDto.from(post.getAuthor()));
        dto.setLikeCount(post.getLikeCount());
        dto.setCommentCount(post.getCommentCount());
        dto.setLikedByMe(likedByMe);
        dto.setCreatedAt(post.getCreatedAt());
        dto.setUpdatedAt(post.getUpdatedAt());
        return dto;
    }
}
