package com.example.petcare.review.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@AllArgsConstructor
public class MasterReviewsResponse {
    private BigDecimal averageRating;
    private Integer total;
    private List<ReviewItemResponse> items;
}