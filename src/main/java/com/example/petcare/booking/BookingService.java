package com.example.petcare.booking;

import com.example.petcare.booking.dto.BookingRequest;
import com.example.petcare.booking.dto.BookingResponse;
import com.example.petcare.entity.Booking;
import com.example.petcare.entity.Notification;
import com.example.petcare.entity.User;
import com.example.petcare.entity.enums.BookingStatus;
import com.example.petcare.entity.enums.NotificationStatus;
import com.example.petcare.repository.BookingRepository;
import com.example.petcare.repository.NotificationRepository;
import com.example.petcare.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BookingService {
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    @Transactional
    public BookingResponse createBooking(UUID ownerId, BookingRequest request) {
        UUID masterId = UUID.fromString(request.getMasterId());
        User master = userRepository.findById(masterId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Master not found"));
        User owner = userRepository.findById(ownerId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found"));
        Booking booking = new Booking();
        booking.setMaster(master);
        booking.setOwner(owner.getOwnerProfile());
        booking.setDate(LocalDate.parse(request.getDate()));
        booking.setAllDay(request.getAllDay());
        if (request.getStartTime() != null && !request.getStartTime().isEmpty()) {
            booking.setStartTime(LocalTime.parse(request.getStartTime()));
        }
        if (request.getEndTime() != null && !request.getEndTime().isEmpty()) {
            booking.setEndTime(LocalTime.parse(request.getEndTime()));
        }
        booking.setStatus(BookingStatus.PENDING);
        bookingRepository.save(booking);
        Notification notification = new Notification();
        notification.setUser(master);
        notification.setBooking(booking);
        notification.setDate(booking.getDate());
        notification.setStartTime(booking.getStartTime());
        notification.setEndTime(booking.getEndTime());
        notification.setRead(false);
        notification.setStatus(NotificationStatus.NEW);
        String clientName = owner.getName();
        if (clientName == null || clientName.isEmpty()) {
            clientName = "Клиент";
        }
        notification.setTitle(clientName);
        notificationRepository.save(notification);
        String statusText = "PENDING";
        if (booking.getStatus() != null) {
            statusText = booking.getStatus().name();
        }
        Notification ownerNotification = new Notification();
        ownerNotification.setUser(owner);
        ownerNotification.setBooking(booking);
        ownerNotification.setDate(booking.getDate());
        ownerNotification.setStartTime(booking.getStartTime());
        ownerNotification.setEndTime(booking.getEndTime());
        ownerNotification.setRead(false);
        ownerNotification.setStatus(NotificationStatus.NEW);

        String masterName = master.getName();
        if (masterName == null || masterName.isEmpty()) {
            masterName = "Исполнитель";
        }
        ownerNotification.setTitle(masterName);
        notificationRepository.save(ownerNotification);
        return new BookingResponse(booking.getId(), statusText);
    }
}
