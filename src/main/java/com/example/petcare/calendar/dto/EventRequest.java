package com.example.petcare.calendar.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class EventRequest {
    private String date;
    private Boolean allDay;
    private String startTime;
    private String endTime;
    private String title;
}
