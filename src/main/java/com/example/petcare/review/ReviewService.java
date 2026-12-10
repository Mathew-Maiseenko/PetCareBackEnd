package com.example.petcare.review;

import com.example.petcare.entity.Reviews;
import com.example.petcare.entity.User;
import com.example.petcare.repository.ReviewsRepository;
import com.example.petcare.repository.UserRepository;
import com.example.petcare.review.dto.MasterReviewsResponse;
import com.example.petcare.review.dto.ReviewItemResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReviewService {
    private final UserRepository userRepository;
    private final ReviewsRepository reviewsRepository;

    @Transactional(readOnly = true)
    public MasterReviewsResponse getMasterReviews(UUID masterId) {
        User master = userRepository.findById(masterId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Master not found"));
        BigDecimal averageRating = BigDecimal.ZERO;
        Integer totalReviews = 0;
        if (master.getNurseProfile() != null) {
            averageRating = master.getNurseProfile().getRating();
            totalReviews = master.getNurseProfile().getReviewsCount();
        }
        else if (master.getHotelProfile() != null) {
            averageRating = master.getHotelProfile().getRating();
            totalReviews = master.getHotelProfile().getReviewsCount();
        }
        List<ReviewItemResponse> items = new ArrayList<>();
        List<Reviews> allReviews = reviewsRepository.findAll();
        for (Reviews review : allReviews) {
            if (review.getMaster() != null && review.getMaster().getId().equals(masterId)) {
                String authorName = "Unknown";
                String authorAvatar = null;
                if (review.getAuthor() != null) {
                    authorName = review.getAuthor().getName();
                    authorAvatar = review.getAuthor().getAvatar();
                }
                items.add(new ReviewItemResponse(review.getId(), authorName, authorAvatar, review.getRating(), review.getText()));
            }
        }
        return new MasterReviewsResponse(averageRating, totalReviews, items);
    }
}
