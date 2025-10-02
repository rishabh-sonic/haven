package com.haven.service;

import com.haven.dto.CommentDto;
import com.haven.dto.CommentRequest;
import com.haven.model.Comment;
import com.haven.model.Post;
import com.haven.model.User;
import com.haven.repository.CommentRepository;
import com.haven.repository.LikeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final LikeRepository likeRepository;
    private final PostService postService;
    private final NotificationService notificationService;

    @Transactional
    public CommentDto addComment(Long postId, CommentRequest req, User author) {
        Post post = postService.getPostEntity(postId);

        Comment parent = null;
        if (req.getParentId() != null) {
            parent = commentRepository.findById(req.getParentId())
                    .orElseThrow(() -> new IllegalArgumentException("Parent comment not found"));
        }

        Comment comment = Comment.builder()
                .body(req.getBody())
                .post(post)
                .author(author)
                .parent(parent)
                .build();
        comment = commentRepository.save(comment);
        postService.incrementCommentCount(postId);

        // Notify post author if someone else commented
        if (!post.getAuthor().getId().equals(author.getId())) {
            notificationService.createNotification(
                    post.getAuthor(), author, "COMMENT", "POST", postId,
                    author.getUsername() + " commented on your post");
        }
        // Notify parent comment author if it's a reply
        if (parent != null && !parent.getAuthor().getId().equals(author.getId())) {
            notificationService.createNotification(
                    parent.getAuthor(), author, "REPLY", "COMMENT", parent.getId(),
                    author.getUsername() + " replied to your comment");
        }

        searchService(comment);
        return CommentDto.from(comment, false);
    }

    @Transactional(readOnly = true)
    public List<CommentDto> getComments(Long postId, Long currentUserId) {
        return commentRepository.findTopLevelByPostIdWithReplies(postId)
                .stream()
                .map(c -> {
                    boolean liked = currentUserId != null &&
                            likeRepository.existsByUserIdAndTargetTypeAndTargetId(currentUserId, "COMMENT", c.getId());
                    return CommentDto.from(c, liked);
                })
                .collect(Collectors.toList());
    }

    public Comment getCommentEntity(Long id) {
        return commentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Comment not found"));
    }

    // placeholder kept minimal — search indexing for comments happens via SearchService
    private void searchService(Comment comment) {
        // intentionally lightweight; comment content indexed separately
    }
}
