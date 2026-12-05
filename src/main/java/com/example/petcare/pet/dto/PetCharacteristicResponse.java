package com.example.petcare.pet.dto;

import com.example.petcare.entity.PetCharacteristic;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PetCharacteristicResponse {
    private String id;
    private String name;

    public static PetCharacteristicResponse from(PetCharacteristic characteristic) {
        PetCharacteristicResponse response = new PetCharacteristicResponse();
        response.setId(characteristic.getId().toString());
        response.setName(characteristic.getName());
        return response;
    }
}