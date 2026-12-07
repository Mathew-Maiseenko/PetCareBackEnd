package com.example.petcare.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class BookingResponse {
    private UUID id;
    private String status;
}
