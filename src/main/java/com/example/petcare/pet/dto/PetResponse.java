package com.example.petcare.pet.dto;

import com.example.petcare.entity.Pet;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PetResponse {
    private String id;
    private String name;
    private String avatar;
    private String breed;
    private String gender;

    public static PetResponse from(Pet pet) {
        PetResponse response = new PetResponse();
        response.setId(pet.getId().toString());
        response.setName(pet.getName());
        response.setAvatar(pet.getAvatar());
        response.setBreed(pet.getBreed());
        response.setGender(pet.getGender() != null ? pet.getGender().name() : null);
        return response;
    }
}