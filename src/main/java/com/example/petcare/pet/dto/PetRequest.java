package com.example.petcare.pet.dto;

import com.example.petcare.entity.enums.Gender;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PetRequest {
    private String name;
    private String breed;
    private Gender gender;
    private Integer age;
    private String description;
    private Boolean isSterilized;
    private String petType;
}