package com.example.petcare.pet.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PetCreateResponse {
    private String id;
    private boolean success;
}