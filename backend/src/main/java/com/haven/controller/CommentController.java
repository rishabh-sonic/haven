package com.haven.controller;

import com.haven.dto.CommentDto;
import com.haven.dto.CommentRequest;
import com.haven.model.User;
import com.haven.service.CommentService;
import com.haven.service.LikeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;
    private final LikeService likeService;

    @GetMapping
    public ResponseEntity<List<CommentDto>> getComments(
            @PathVariable Long postId,
            @AuthenticationPrincipal User user) {
        Long userId = user != null ? user.getId() : null;
        return ResponseEntity.ok(commentService.getComments(postId, userId));
    }

    @PostMapping
    public ResponseEntity<CommentDto> addComment(
            @PathVariable Long postId,
            @Valid @RequestBody CommentRequest req,
            @AuthenticationPrincipal User user) {
        return ResponseEntity.ok(commentService.addComment(postId, req, user));
    }

    @PostMapping("/{commentId}/like")
    public ResponseEntity<Map<String, Object>> likeComment(
            @PathVariable Long postId,
            @PathVariable Long commentId,
            @AuthenticationPrincipal User user) {
        boolean liked = likeService.toggleCommentLike(commentId, user);
        return ResponseEntity.ok(Map.of("liked", liked));
    }
}
