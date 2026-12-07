package com.example.petcare.calendar.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class EventResponse {
    private UUID id;
    private String date;
    private Boolean allDay;
    private String startTime;
    private String endTime;
    private String title;
}
