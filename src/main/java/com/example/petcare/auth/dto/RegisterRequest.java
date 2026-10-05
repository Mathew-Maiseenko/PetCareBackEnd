package com.example.petcare.auth.dto;

import com.example.petcare.entity.enums.UserRole;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class RegisterRequest {

    @NotNull
    private UserRole role;

    @NotBlank
    private String phone;

    @NotBlank
    private String country;

    @NotBlank
    private String password;

    private String name;

    private String petType;
    private String breed;
    private Integer age;
    private Boolean hasVaccination;

    private Integer experienceYears;
    private Integer cost;
    private Boolean hasEducation;

    private String hotelName;
    private String address;
    private Boolean worksByContract;
}
