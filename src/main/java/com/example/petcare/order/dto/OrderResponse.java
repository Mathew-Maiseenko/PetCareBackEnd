package com.example.petcare.order.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class OrderResponse {
    private UUID id;
    private UUID clientId;
    private String clientName;
    private String clientAvatar;
    private String date;
    private Boolean allDay;
    private String startTime;
    private String endTime;
    private String status;
}
