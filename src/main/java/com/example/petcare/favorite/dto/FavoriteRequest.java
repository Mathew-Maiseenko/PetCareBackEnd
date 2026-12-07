package com.example.petcare.favorite.dto;

import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

@Getter
@Setter
public class FavoriteRequest {
    private UUID masterId;
}