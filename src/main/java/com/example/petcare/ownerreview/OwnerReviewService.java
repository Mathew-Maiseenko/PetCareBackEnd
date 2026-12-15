package com.example.petcare.ownerreview;

import com.example.petcare.entity.Booking;
import com.example.petcare.entity.Reviews;
import com.example.petcare.entity.User;
import com.example.petcare.entity.ZooNurse;
import com.example.petcare.entity.enums.BookingStatus;
import com.example.petcare.entity.enums.UserRole;
import com.example.petcare.ownerreview.dto.PendingServiceReviewResponse;
import com.example.petcare.ownerreview.dto.SubmitServiceReviewRequest;
import com.example.petcare.repository.BookingRepository;
import com.example.petcare.repository.ReviewsRepository;
import com.example.petcare.repository.UserRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class OwnerReviewService {

    private final UserRepository userRepository;
    private final BookingRepository bookingRepository;
    private final ReviewsRepository reviewsRepository;

    @Transactional(readOnly = true)
    public Optional<PendingServiceReviewResponse> findPendingReview(UUID userId) {
        User user = requirePetOwner(userId);

        List<Booking> completed = bookingRepository.findByOwner_UserIdAndStatus(
                user.getId(),
                BookingStatus.COMPLETED
        );

        Instant now = Instant.now();

        for (Booking booking : completed) {
            if (booking.isReviewDismissed()) {
                continue;
            }
            Optional<Instant> serviceEndedAt = resolveServiceEndedAt(booking);
            if (serviceEndedAt.isEmpty()) {
                continue;
            }
            if (serviceEndedAt.get().plus(1, ChronoUnit.DAYS).isAfter(now)) {
                continue;
            }
            if (reviewsRepository.existsByBooking_Id(booking.getId())) {
                continue;
            }
            if (booking.getMaster() == null) {
                continue;
            }

            PendingServiceReviewResponse response = new PendingServiceReviewResponse();
            response.setOrderId(booking.getId());
            response.setProviderId(booking.getMaster().getId());
            response.setProviderName(booking.getMaster().getName());
            response.setProviderAvatarUrl(booking.getMaster().getAvatar());
            response.setServiceCompletedAt(serviceEndedAt.get());
            return Optional.of(response);
        }

        return Optional.empty();
    }

    @Transactional
    public void submitReview(UUID userId, SubmitServiceReviewRequest request) {
        User ownerUser = requirePetOwner(userId);
        Booking booking = requireReviewableBooking(ownerUser.getId(), request.getOrderId());

        User master = booking.getMaster();
        if (master == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "У заказа нет исполнителя");
        }

        String text = request.getComment() != null ? request.getComment().trim() : "";

        Reviews review = Reviews.builder()
                .author(ownerUser)
                .master(master)
                .booking(booking)
                .rating(request.getRating())
                .text(text)
                .build();
        reviewsRepository.save(review);

        ZooNurse nurse = booking.getNurse();
        if (nurse != null) {
            nurse.setReviewsCount(nurse.getReviewsCount() + 1);
        }
        updateMasterRating(master);
    }

    @Transactional
    public void dismissReview(UUID userId, UUID orderId) {
        User ownerUser = requirePetOwner(userId);
        Booking booking = requireReviewableBooking(ownerUser.getId(), orderId);
        booking.setReviewDismissed(true);
    }

    private User requirePetOwner(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (user.getRole() != UserRole.PET_OWNER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Доступ только для владельца питомца");
        }

        if (user.getOwnerProfile() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Профиль владельца не найден");
        }

        return user;
    }

    private Booking requireReviewableBooking(UUID ownerUserId, UUID orderId) {
        Booking booking = bookingRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заказ не найден"));

        if (booking.getOwner() == null || !ownerUserId.equals(booking.getOwner().getUserId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нет доступа к заказу");
        }

        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Заказ ещё не выполнен");
        }

        if (reviewsRepository.existsByBooking_Id(booking.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Отзыв уже оставлен");
        }

        return booking;
    }

    private Optional<Instant> resolveServiceEndedAt(Booking booking) {
        if (booking.getDate() == null || booking.getEndTime() == null) {
            return Optional.empty();
        }

        return Optional.of(
                booking.getDate()
                        .atTime(booking.getEndTime())
                        .atZone(ZoneId.systemDefault())
                        .toInstant()
        );
    }

    private void updateMasterRating(User master) {
        List<Reviews> allReviews = reviewsRepository.findAll();
        int sum = 0;
        int count = 0;
        for (Reviews review : allReviews) {
            if (review.getMaster() != null && review.getMaster().getId().equals(master.getId())) {
                sum += review.getRating();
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