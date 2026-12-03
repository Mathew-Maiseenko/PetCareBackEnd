package com.example.petcare.notification;

import com.example.petcare.notification.dto.UnreadCountResponse;
import com.example.petcare.repository.NotificationRepository;
import com.example.petcare.entity.Notification;
import com.example.petcare.entity.enums.NotificationStatus;
import com.example.petcare.notification.dto.NotificationResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepository;

    @Transactional(readOnly = true)
    public UnreadCountResponse getUnreadCount(UUID userId) {
        long count = notificationRepository.countByUserIdAndIsReadFalse(userId);
        return new UnreadCountResponse(count);
    }

    @Transactional(readOnly = true)
    public Page<NotificationResponse> getNotifications(UUID userId, String status, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<Notification> notifications;

        if (status == null || status.isBlank()) {
            notifications = notificationRepository.findByUserId(userId, pageable);
        } else {
            try {
                NotificationStatus enumStatus = NotificationStatus.valueOf(status.toUpperCase());
                notifications = notificationRepository.findByUserIdAndStatus(userId, enumStatus, pageable);
            } catch (IllegalArgumentException e) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status: " + status);
            }
        }

        return notifications.map(NotificationResponse::from);
    }
}