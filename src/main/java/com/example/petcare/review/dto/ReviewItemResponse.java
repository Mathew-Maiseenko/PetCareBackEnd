package com.example.petcare.review.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class ReviewItemResponse {
    private UUID id;
    private String authorName;
    private String authorAvatar;
    private Integer rating;
    private String text;
}