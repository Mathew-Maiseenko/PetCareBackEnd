package com.example.petcare.ownerreview.dto;

import java.time.Instant;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PendingServiceReviewResponse {

    private UUID orderId;
    private UUID providerId;
    private String providerName;
    private String providerAvatarUrl;
    private Instant serviceCompletedAt;
}