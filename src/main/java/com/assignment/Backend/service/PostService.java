package com.assignment.Backend.service;

import com.assignment.Backend.dto.PostRequest;
import com.assignment.Backend.model.Post;
import com.assignment.Backend.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PostService {
    @Autowired
    private final PostRepository postRepository;

    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public Post createPost(PostRequest request) {
        Post post = new Post();
        post.setAuthor_id(request.getAuthorId());
        post.setAuthorType(request.getAuthorType());
        post.setContent(request.getContent());

        return postRepository.save(post);
    }
}