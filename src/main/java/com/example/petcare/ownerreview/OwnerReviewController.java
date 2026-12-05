package com.example.petcare.ownerreview;

import com.example.petcare.ownerreview.dto.PendingServiceReviewResponse;
import com.example.petcare.ownerreview.dto.SubmitServiceReviewRequest;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pet-owner")
@RequiredArgsConstructor
public class OwnerReviewController {

    private final OwnerReviewService ownerReviewService;

    @GetMapping("/pending-service-review")
    public ResponseEntity<PendingServiceReviewResponse> getPendingReview(Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        return ownerReviewService.findPendingReview(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @PostMapping("/service-reviews")
    public void submitReview(
            Authentication authentication,
            @Valid @RequestBody SubmitServiceReviewRequest request
    ) {
        UUID userId = (UUID) authentication.getPrincipal();
        ownerReviewService.submitReview(userId, request);
    }

    @PostMapping("/pending-service-review/{orderId}/dismiss")
    public void dismissReview(
            Authentication authentication,
            @PathVariable UUID orderId
    ) {
        UUID userId = (UUID) authentication.getPrincipal();
        ownerReviewService.dismissReview(userId, orderId);
    }
}