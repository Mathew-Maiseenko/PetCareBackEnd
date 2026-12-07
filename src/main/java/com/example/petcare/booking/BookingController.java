package com.example.petcare.booking;

import com.example.petcare.booking.dto.BookingRequest;
import com.example.petcare.booking.dto.BookingResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse createBooking(Authentication authentication, @RequestBody BookingRequest request) {
        UUID ownerId = (UUID) authentication.getPrincipal();
        return bookingService.createBooking(ownerId, request);
    }
}
