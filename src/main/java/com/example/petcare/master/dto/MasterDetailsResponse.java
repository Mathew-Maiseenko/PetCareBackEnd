package com.example.petcare.master.dto;

import com.example.petcare.entity.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class MasterDetailsResponse {
    private UUID id;
    private String name;
    private String avatar;
    private UserRole role;
    private String description;
    private BigDecimal rating;
    private Integer reviewsCount;
    private BigDecimal price;
    private String city;
    private String phone;
    private List<String> services;
}