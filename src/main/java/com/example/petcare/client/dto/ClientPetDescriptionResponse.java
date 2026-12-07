package com.example.petcare.client.dto;

import com.example.petcare.entity.Pet;
import com.example.petcare.entity.PetCharacteristic;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Getter
@Setter
@NoArgsConstructor
public class ClientPetDescriptionResponse {
    private String description;
    private List<String> characteristics;
}