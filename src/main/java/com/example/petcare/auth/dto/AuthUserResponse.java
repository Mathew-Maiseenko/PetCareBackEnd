package com.example.petcare.auth.dto;

import com.example.petcare.entity.User;
import com.example.petcare.entity.enums.UserRole;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class AuthUserResponse {

    private UUID id;
    private UserRole role;
    private String phone;
    private String country;
    private String name;
    private String hotelName;

    public static AuthUserResponse from(User user) {
        String hotelName = user.getHotelProfile() != null ? user.getHotelProfile().getHotelName() : null;
        return new AuthUserResponse(
                user.getId(),
                user.getRole(),
                user.getTelephone(),
                user.getCountry(),
                user.getName(),
                hotelName
        );
    }
}
