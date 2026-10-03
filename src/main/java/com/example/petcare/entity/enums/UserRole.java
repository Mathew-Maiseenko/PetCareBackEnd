package com.example.petcare.entity.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum UserRole {
    PET_OWNER("pet_owner"),
    ZOO_NURSE("pet_nurse"),
    ZOO_HOTEL("pet_hotel");

    private final String jsonValue;

    UserRole(String jsonValue) {
        this.jsonValue = jsonValue;
    }

    @JsonValue
    public String getJsonValue() {
        return jsonValue;
    }

    @JsonCreator
    public static UserRole fromJson(String value) {
        for (UserRole role : values()) {
            if (role.jsonValue.equals(value)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Unknown role: " + value);
    }
}
