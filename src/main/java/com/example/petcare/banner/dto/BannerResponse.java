package com.example.petcare.banner.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class BannerResponse {
    private UUID id;
    private String imageUrl;
}
