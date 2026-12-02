package com.example.petcare.review;

import com.example.petcare.review.dto.MasterReviewsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/masters/{id}/reviews")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;

    @GetMapping
    public MasterReviewsResponse getReviews(@PathVariable UUID id) {
        return reviewService.getMasterReviews(id);
    }
}
