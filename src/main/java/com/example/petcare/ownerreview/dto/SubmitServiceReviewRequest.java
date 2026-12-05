package com.example.petcare.ownerreview.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SubmitServiceReviewRequest {

    @NotNull
    private UUID orderId;

    @NotNull
    @Min(1)
    @Max(5)
    private Integer rating;

    private String comment;
}