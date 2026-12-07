package com.example.petcare.pet.dto;

import com.example.petcare.entity.PetBreed;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PetBreedResponse {
    private String id;
    private String name;

    public static PetBreedResponse from(PetBreed breed) {
        PetBreedResponse response = new PetBreedResponse();
        response.setId(breed.getId().toString());
        response.setName(breed.getName());
        return response;
    }
}