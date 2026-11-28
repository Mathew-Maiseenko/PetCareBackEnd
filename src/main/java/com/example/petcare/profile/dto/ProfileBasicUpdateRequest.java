package com.example.petcare.profile.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ProfileBasicUpdateRequest {

    private String firstName;
    private String birthDate;
    private String phone;
}