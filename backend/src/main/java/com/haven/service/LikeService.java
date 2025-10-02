package com.haven.service;

import com.haven.model.Comment;
import com.haven.model.Like;
import com.haven.model.Post;
import com.haven.model.User;
import com.haven.repository.CommentRepository;
import com.haven.repository.LikeRepository;
import com.haven.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LikeService {

    private final LikeRepository likeRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final NotificationService notificationService;

    @Transactional
    public boolean togglePostLike(Long postId, User user) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));

        Optional<Like> existing = likeRepository.findByUserIdAndTargetTypeAndTargetId(
                user.getId(), "POST", postId);

        if (existing.isPresent()) {
            likeRepository.delete(existing.get());
            post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
            postRepository.save(post);
            return false;
        } else {
            likeRepository.save(Like.builder()
                    .user(user)
                    .targetType("POST")
                    .targetId(postId)
                    .build());
            post.setLikeCount(post.getLikeCount() + 1);
            postRepository.save(post);

            if (!post.getAuthor().getId().equals(user.getId())) {
                notificationService.createNotification(
                        post.getAuthor(), user, "LIKE", "POST", postId,
                        user.getUsername() + " liked your post");
            }
            return true;
        }
    }

    @Transactional
    public boolean toggleCommentLike(Long commentId, User user) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found"));

        Optional<Like> existing = likeRepository.findByUserIdAndTargetTypeAndTargetId(
                user.getId(), "COMMENT", commentId);

        if (existing.isPresent()) {
            likeRepository.delete(existing.get());
            comment.setLikeCount(Math.max(0, comment.getLikeCount() - 1));
            commentRepository.save(comment);
            return false;
        } else {
            likeRepository.save(Like.builder()
                    .user(user)
                    .targetType("COMMENT")
                    .targetId(commentId)
                    .build());
            comment.setLikeCount(comment.getLikeCount() + 1);
            commentRepository.save(comment);

            if (!comment.getAuthor().getId().equals(user.getId())) {
                notificationService.createNotification(
                        comment.getAuthor(), user, "LIKE", "COMMENT", commentId,
                        user.getUsername() + " liked your comment");
            }
            return true;
        }
    }
}
