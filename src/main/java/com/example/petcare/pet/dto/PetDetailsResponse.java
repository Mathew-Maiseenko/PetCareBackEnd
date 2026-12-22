package com.example.petcare.pet.dto;

import com.example.petcare.entity.Pet;
import com.example.petcare.entity.PetAction;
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
public class PetDetailsResponse {
    private String id;
    private String name;
    private String avatar;
    private String breed;
    private String gender;
    private int age;
    private String description;
    private boolean isSterilized;
    private List<String> actions;

    public static PetDetailsResponse from(Pet pet) {
        PetDetailsResponse response = new PetDetailsResponse();
        response.setId(pet.getId().toString());
        response.setName(pet.getName());
        response.setAvatar(pet.getAvatar());
        response.setBreed(pet.getBreed());
        response.setGender(pet.getGender() != null ? pet.getGender().name() : null);
        response.setAge(pet.getAge());
        response.setDescription(pet.getDescription());
        response.setSterilized(pet.isSterilized());
        if (pet.getEmergencyActions() != null && !pet.getEmergencyActions().isEmpty()) {
            List<String> actionTitles = pet.getEmergencyActions().stream()
                    .map(PetAction::getTitle)
                    .collect(Collectors.toList());
            response.setActions(actionTitles);
        } else {
            response.setActions(Collections.emptyList());
        }
        return response;
    }
}