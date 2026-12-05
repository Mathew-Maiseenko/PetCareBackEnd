package com.example.petcare.pet.dto;

import com.example.petcare.entity.enums.Gender;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class PetRequest {
    private String name;
    private String avatar;
    private String breed;
    private Gender gender;
    private Integer age;
    private String description;
    private Boolean isSterilized;
    private String petType;
    private List<UUID> characteristics;
}