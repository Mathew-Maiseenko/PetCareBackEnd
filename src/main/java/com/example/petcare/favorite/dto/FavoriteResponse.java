package com.example.petcare.favorite.dto;

import com.example.petcare.entity.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class FavoriteResponse {
    private UUID id;
    private String name;
    private String avatar;
    private UserRole role;
}
