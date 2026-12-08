package com.example.petcare.review;

import com.example.petcare.review.dto.MasterReviewsRequest;
import com.example.petcare.review.dto.MasterReviewsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createReview(Authentication authentication, @PathVariable UUID id, @RequestBody MasterReviewsRequest request) {
        UUID authorId = (UUID) authentication.getPrincipal();
        reviewService.createReview(authorId, id, request);
    }
}
