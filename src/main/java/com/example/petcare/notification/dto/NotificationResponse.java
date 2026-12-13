package com.example.petcare.notification.dto;

import com.example.petcare.entity.Notification;
import java.time.format.DateTimeFormatter;
import com.example.petcare.entity.User;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class NotificationResponse {
    private String id;
    private String clientId;
    private String name;
    private String avatar;
    private String date;
    private String startTime;
    private String endTime;
    private String status;
    private String bookingStatus;

    public static NotificationResponse from(Notification notification) {
        NotificationResponse response = new NotificationResponse();
        response.setId(notification.getId().toString());

        User ownerUser = null;
        if (notification.getBooking() != null && notification.getBooking().getOwner() != null) {
            ownerUser = notification.getBooking().getOwner().getUser();
        }

        if (ownerUser != null) {
            response.setClientId(ownerUser.getId().toString());
        }

        User displayUser = (ownerUser != null) ? ownerUser : notification.getUser();
        if (displayUser != null) {
            String displayName = displayUser.getName();
            if (displayName == null || displayName.isBlank()) {
                displayName = displayUser.getTelephone();
            }
            response.setName(displayName);
            response.setAvatar(displayUser.getAvatar());
        }

        if (notification.getDate() != null) {
            response.setDate(notification.getDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        }
        if (notification.getStartTime() != null) {
            response.setStartTime(notification.getStartTime().format(DateTimeFormatter.ofPattern("HH:mm")));
        }
        if (notification.getEndTime() != null) {
            response.setEndTime(notification.getEndTime().format(DateTimeFormatter.ofPattern("HH:mm")));
        }

        if (notification.getStatus() != null) {
            response.setStatus(notification.getStatus().name().toLowerCase());
        } else {
            response.setStatus(notification.isRead() ? "older" : "new");
        }

        if (notification.getBooking() != null && notification.getBooking().getStatus() != null) {
            response.setBookingStatus(notification.getBooking().getStatus().name());
        } else {
            response.setBookingStatus("PENDING");
        }

        return response;
    }
}