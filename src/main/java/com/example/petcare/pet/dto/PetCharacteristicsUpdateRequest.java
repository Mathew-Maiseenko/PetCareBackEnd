package com.example.petcare.pet.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class PetCharacteristicsUpdateRequest {
    private List<UUID> characteristics;
}