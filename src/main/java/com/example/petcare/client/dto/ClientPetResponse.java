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
public class ClientPetResponse {
    private String id;
    private String name;
    private String breed;
    private String type;
    private String gender;
    private int age;
    private boolean isSterilized;
    private String description;
    private String avatar;
    private List<String> emergencyActions;
}