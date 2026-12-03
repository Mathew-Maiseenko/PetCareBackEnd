package com.example.petcare.booking.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookingRequest {
    private String masterId;
    private String date;
    private Boolean allDay;
    private String startTime;
    private String endTime;
}
