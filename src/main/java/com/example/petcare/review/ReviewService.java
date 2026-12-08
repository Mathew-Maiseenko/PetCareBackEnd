package com.example.petcare.review;

import com.example.petcare.entity.Reviews;
import com.example.petcare.entity.User;
import com.example.petcare.repository.ReviewsRepository;
import com.example.petcare.repository.UserRepository;
import com.example.petcare.review.dto.MasterReviewsRequest;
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
                if (review.getAuthor() != null) {
                    authorName = review.getAuthor().getName();
                }
                items.add(new ReviewItemResponse(review.getId(), authorName, review.getRating(), review.getText()));
            }
        }
        return new MasterReviewsResponse(averageRating, totalReviews, items);
    }

    @Transactional
    public void createReview(UUID authorId, UUID masterId, MasterReviewsRequest request) {
        User author = userRepository.findById(authorId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Author not found"));
        User master = userRepository.findById(masterId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Master not found"));
        if (!author.getRole().getJsonValue().equals("pet_owner")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only owners can leave reviews");
        }
        Reviews review = new Reviews();
        review.setAuthor(author);
        review.setMaster(master);
        review.setRating(request.getRating());
        review.setText(request.getText());
        reviewsRepository.save(review);
        List<Reviews> allMasterReviews = reviewsRepository.findAll();
        int sum = 0;
        int count = 0;
        for (Reviews r : allMasterReviews) {
            if (r.getMaster() != null && r.getMaster().getId().equals(masterId)) {
                sum += r.getRating();
                count++;
            }
        }
        if (count > 0) {
            BigDecimal newRating = BigDecimal.valueOf(sum).divide(BigDecimal.valueOf(count), 1, RoundingMode.HALF_UP);
            if (master.getNurseProfile() != null) {
                master.getNurseProfile().setRating(newRating);
                master.getNurseProfile().setReviewsCount(count);
            }
            else if (master.getHotelProfile() != null) {
                master.getHotelProfile().setRating(newRating);
                master.getHotelProfile().setReviewsCount(count);
            }
            userRepository.save(master);
        }
    }
}
