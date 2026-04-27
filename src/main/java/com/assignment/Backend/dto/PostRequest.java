package com.assignment.Backend.dto;

import com.assignment.Backend.enums.AuthorType;
import lombok.Data;

@Data
public class PostRequest {
    private Long authorId;
    private AuthorType authorType;
    private String content;
}