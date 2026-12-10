package com.example.petcare.pet.dto;

import com.example.petcare.entity.Pet;
import com.example.petcare.entity.PetAction;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class PetResponse {
    private String id;
    private String name;
    private String avatar;
    private String breed;
    private String gender;
    private Integer age;
    private String description;
    private String type;
    private List<String> characteristics;

    public static PetResponse from(Pet pet) {
        PetResponse response = new PetResponse();
        response.setId(pet.getId().toString());
        response.setName(pet.getName());
        response.setAvatar(pet.getAvatar());
        response.setBreed(pet.getBreed());
        response.setGender(pet.getGender() != null ? pet.getGender().name() : null);
        response.setAge(pet.getAge());
        response.setType(pet.getPetType());
        response.setDescription(pet.getDescription());
        if (pet.getEmergencyActions() != null) {
            response.setCharacteristics(
                    pet.getEmergencyActions().stream().map(PetAction::getTitle).toList()
            );
        } else {
            response.setCharacteristics(List.of());
        }
        return response;
    }
}