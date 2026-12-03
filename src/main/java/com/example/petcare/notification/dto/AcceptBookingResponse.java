package com.example.petcare.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AcceptBookingResponse {
    private boolean success;
    private String status;
}