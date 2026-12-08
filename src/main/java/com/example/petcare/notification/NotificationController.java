package com.example.petcare.notification;

import com.example.petcare.notification.dto.NotificationResponse;
import com.example.petcare.notification.dto.UnreadCountResponse;
import com.example.petcare.notification.dto.BookingActionResponse;

import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping("/unread-count")
    public UnreadCountResponse getUnreadCount(Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        return notificationService.getUnreadCount(userId);
    }

    @GetMapping
    public List<NotificationResponse> getNotifications(
            Authentication authentication,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        UUID userId = (UUID) authentication.getPrincipal();
        return notificationService.getNotifications(userId, status, page, size);
    }

    @PostMapping("/{id}/accept")
    public BookingActionResponse acceptBooking(Authentication authentication, @PathVariable UUID id) {
        UUID userId = (UUID) authentication.getPrincipal();
        return notificationService.acceptBooking(id, userId);
    }

    @PostMapping("/{id}/reject")
    public BookingActionResponse rejectBooking(Authentication authentication, @PathVariable UUID id) {
        UUID userId = (UUID) authentication.getPrincipal();
        return notificationService.rejectBooking(id, userId);
    }
}