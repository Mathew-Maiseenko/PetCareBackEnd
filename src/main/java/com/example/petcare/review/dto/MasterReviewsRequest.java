package com.example.petcare.review.dto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MasterReviewsRequest {
    private Integer rating;
    private String text;
}