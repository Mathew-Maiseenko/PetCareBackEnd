package com.example.petcare.owner.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OwnerProfileUpdateRequest {
    private String name;
    private String phone;
    private String avatar;
}