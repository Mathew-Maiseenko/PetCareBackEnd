package com.example.petcare.client.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ClientProfileResponse {
    private String id;
    private String name;
    private String avatar;
    private String phone;
    private boolean isBlocked;
}