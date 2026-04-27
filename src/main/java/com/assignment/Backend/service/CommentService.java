package com.assignment.Backend.service;

import com.assignment.Backend.dto.CommentRequest;
import com.assignment.Backend.enums.AuthorType;
import com.assignment.Backend.model.Comment;
import com.assignment.Backend.model.Post;
import com.assignment.Backend.repository.CommentRepository;
import com.assignment.Backend.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final RedisService redisService;

    public Comment addComment(Long postId, CommentRequest request) {

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        int depth = 1;

        if (request.getParentCommentId() != null) {
            Comment parent = commentRepository.findById(request.getParentCommentId())
                    .orElseThrow(() -> new RuntimeException("Parent not found"));

            depth = parent.getDepthLevel() + 1;

            if (depth > 20) {
                throw new RuntimeException("Max depth exceeded");
            }
        }

        // BOT LOGIC
        if (request.getAuthorType() == AuthorType.BOT) {

            Long count = redisService.incrementBotCount(postId);

            if (count > 100) {
                throw new RuntimeException("Bot limit exceeded");
            }

            Long userId = post.getAuthor_id();

            if (redisService.isCooldownActive(request.getAuthorId(), userId)) {
                throw new RuntimeException("Cooldown active");
            }

            redisService.setCooldown(request.getAuthorId(), userId);

            redisService.incrementVirality(postId, 1);

            // 🔔 Notification
            if (redisService.isUserInCooldown(userId)) {
                redisService.pushNotification(userId,
                        "Bot " + request.getAuthorId() + " replied");
            } else {
                System.out.println("Push Notification Sent to User " + userId);
                redisService.setUserCooldown(userId);
            }

        } else {
            redisService.incrementVirality(postId, 50);
        }

        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setAuthorId(request.getAuthorId());
        comment.setAuthorType(request.getAuthorType());
        comment.setContent(request.getContent());
        comment.setParentCommentId(request.getParentCommentId());
        comment.setDepthLevel(depth);

        return commentRepository.save(comment);
    }
}