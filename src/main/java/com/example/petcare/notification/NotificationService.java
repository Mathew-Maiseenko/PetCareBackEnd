package com.example.petcare.notification;

import com.example.petcare.entity.Booking;
import com.example.petcare.entity.MasterEvent;
import com.example.petcare.entity.enums.BookingStatus;
import com.example.petcare.notification.dto.BookingActionResponse;
import com.example.petcare.notification.dto.UnreadCountResponse;
import com.example.petcare.repository.BookingRepository;
import com.example.petcare.repository.MasterEventRepository;
import com.example.petcare.repository.NotificationRepository;
import com.example.petcare.entity.Notification;
import com.example.petcare.entity.enums.NotificationStatus;
import com.example.petcare.notification.dto.NotificationResponse;

import java.util.List;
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
    private final BookingRepository bookingRepository;
    private final MasterEventRepository eventRepository;

    @Transactional(readOnly = true)
    public UnreadCountResponse getUnreadCount(UUID userId) {
        long count = notificationRepository.countByUserIdAndIsReadFalse(userId);
        return new UnreadCountResponse(count);
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotifications(UUID userId, String status, int page, int size) {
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
        return notifications.map(NotificationResponse::from).getContent();
    }

    @Transactional
    public BookingActionResponse acceptBooking(UUID notificationId, UUID currentUserId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification not found"));
        if (!notification.getUser().getId().equals(currentUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You don't have access to this notification");
        }
        Booking booking = notification.getBooking();
        if (booking == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No booking linked to this notification");
        }
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Booking is not pending");
        }
        booking.setStatus(BookingStatus.ACCEPTED);
        bookingRepository.save(booking);
        MasterEvent event = new MasterEvent();
        event.setMaster(booking.getMaster());
        event.setDate(booking.getDate());
        event.setAllDay(booking.isAllDay());
        event.setStartTime(booking.getStartTime());
        event.setEndTime(booking.getEndTime());
        String clientName = "Клиент";
        if (booking.getOwner() != null && booking.getOwner().getUser() != null) {
            clientName = booking.getOwner().getUser().getName();
        }
        event.setTitle(clientName);
        eventRepository.save(event);
        notification.setRead(true);
        notification.setStatus(NotificationStatus.OLDER);
        notificationRepository.save(notification);
        return new BookingActionResponse(true, booking.getStatus().name());
    }

    @Transactional
    public BookingActionResponse rejectBooking(UUID notificationId, UUID currentUserId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Notification not found"));
        if (notification.getUser() == null || !notification.getUser().getId().equals(currentUserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You don't have access to this notification");
        }
        Booking booking = notification.getBooking();
        if (booking == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No booking linked to this notification");
        }
        booking.setStatus(BookingStatus.REJECTED);
        bookingRepository.save(booking);
        notification.setRead(true);
        notification.setStatus(NotificationStatus.OLDER);
        notificationRepository.save(notification);
        return new BookingActionResponse(true, booking.getStatus().name());
    }
}