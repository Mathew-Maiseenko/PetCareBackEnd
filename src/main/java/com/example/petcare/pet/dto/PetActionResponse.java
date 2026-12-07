package com.example.petcare.pet.dto;

import com.example.petcare.entity.PetAction;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PetActionResponse {
    private String id;
    private String title;

    public static PetActionResponse from(PetAction action) {
        PetActionResponse response = new PetActionResponse();
        response.setId(action.getId().toString());
        response.setTitle(action.getTitle());
        return response;
    }
}