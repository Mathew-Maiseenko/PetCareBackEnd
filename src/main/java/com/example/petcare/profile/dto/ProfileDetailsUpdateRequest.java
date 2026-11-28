package com.example.petcare.profile.dto;

import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ProfileDetailsUpdateRequest {

    private List<String> services;
    private List<String> workCities;
    private String fullDescription;
}