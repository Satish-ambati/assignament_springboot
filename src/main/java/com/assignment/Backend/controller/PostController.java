package com.assignment.Backend.controller;

import com.assignment.Backend.dto.CommentRequest;
import com.assignment.Backend.dto.PostRequest;
import com.assignment.Backend.model.Comment;
import com.assignment.Backend.model.Post;
import com.assignment.Backend.service.CommentService;
import com.assignment.Backend.service.LikeService;
import com.assignment.Backend.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;
    private final CommentService commentService;
    private final LikeService likeService;

    // 1. Create Post
    @PostMapping
    public ResponseEntity<Post> createPost(@RequestBody PostRequest request) {
        return ResponseEntity.ok(postService.createPost(request));
    }

    // 2. Add Comment
    @PostMapping("/{postId}/comments")
    public ResponseEntity<Comment> addComment(
            @PathVariable Long postId,
            @RequestBody CommentRequest request) {

        return ResponseEntity.ok(commentService.addComment(postId, request));
    }


    // 3. Like Post
    @PostMapping("/{postId}/like")
    public ResponseEntity<String> likePost(
            @PathVariable Long postId,
            @RequestParam Long userId) {

        return ResponseEntity.ok(likeService.likePost(postId, userId));
    }
}