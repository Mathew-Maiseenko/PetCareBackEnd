package com.example.petcare.notification.dto;

import com.example.petcare.entity.Notification;
import java.time.format.DateTimeFormatter;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class NotificationResponse {
    private String id;
    private String name;
    private String avatar;
    private String date;
    private String startTime;
    private String endTime;
    private String status;

    public static NotificationResponse from(Notification notification) {
        NotificationResponse response = new NotificationResponse();
        response.setId(notification.getId().toString());

        if (notification.getUser() != null) {
            response.setName(notification.getUser().getName() != null ? notification.getUser().getName()
                    : notification.getUser().getTelephone());
            response.setAvatar(notification.getUser().getAvatar());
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

        return response;
    }
}