package com.assignment.Backend.service;

import com.assignment.Backend.model.PostLike;
import com.assignment.Backend.repository.PostLikeRepository;
import com.assignment.Backend.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LikeService {

    private final PostLikeRepository likeRepository;
    private final PostRepository postRepository;
    private final RedisService redisService;

    public String likePost(Long postId, Long userId) {

        postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        PostLike like = new PostLike();
        like.setPostId(postId);
        like.setUserId(userId);

        likeRepository.save(like);
        redisService.incrementVirality(postId, 20);

        return "Post liked successfully";
    }
}