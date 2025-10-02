package com.haven.service;

import com.haven.dto.PostDto;
import com.haven.dto.PostRequest;
import com.haven.model.Post;
import com.haven.model.User;
import com.haven.repository.LikeRepository;
import com.haven.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final LikeRepository likeRepository;
    private final SearchService searchService;

    @Transactional
    public PostDto createPost(PostRequest req, User author) {
        Post post = Post.builder()
                .title(req.getTitle())
                .body(req.getBody())
                .author(author)
                .build();
        post = postRepository.save(post);
        searchService.indexPost(post);
        return PostDto.from(post, false);
    }

    @Transactional(readOnly = true)
    public Page<PostDto> getFeed(Pageable pageable, Long currentUserId) {
        return postRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(post -> {
                    boolean liked = currentUserId != null &&
                            likeRepository.existsByUserIdAndTargetTypeAndTargetId(currentUserId, "POST", post.getId());
                    return PostDto.from(post, liked);
                });
    }

    @Transactional(readOnly = true)
    public PostDto getPost(Long id, Long currentUserId) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));
        boolean liked = currentUserId != null &&
                likeRepository.existsByUserIdAndTargetTypeAndTargetId(currentUserId, "POST", id);
        return PostDto.from(post, liked);
    }

    @Transactional
    public void deletePost(Long id, User requester) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));
        if (!post.getAuthor().getId().equals(requester.getId())) {
            throw new SecurityException("Not your post");
        }
        searchService.deletePost(id);
        postRepository.delete(post);
    }

    public Post getPostEntity(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Post not found"));
    }

    @Transactional
    public void incrementCommentCount(Long postId) {
        postRepository.findById(postId).ifPresent(post -> {
            post.setCommentCount(post.getCommentCount() + 1);
            postRepository.save(post);
        });
    }
}
