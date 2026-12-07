package com.example.petcare.master.dto;

import com.example.petcare.entity.BaseServiceRoleProfile;
import com.example.petcare.entity.User;
import com.example.petcare.entity.ZooHotel;
import com.example.petcare.entity.ZooNurse;
import com.example.petcare.entity.enums.UserRole;
import java.util.Collections;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MasterCardResponse {

    private String id;
    private String name;
    private String avatar;
    private String description;
    private Double rating;
    private Integer price;
    private String city;
    private String phone;
    private List<String> services;

    public static MasterCardResponse from(User user) {
        MasterCardResponse response = new MasterCardResponse();
        response.setId(user.getId().toString());
        response.setPhone(user.getTelephone());
        response.setAvatar(user.getAvatar());
        BaseServiceRoleProfile profile = null;

        if (user.getRole() == UserRole.ZOO_NURSE) {
            response.setName(user.getName());
            profile = user.getNurseProfile();
        } else if (user.getRole() == UserRole.ZOO_HOTEL) {
            ZooHotel hotel = user.getHotelProfile();
            if (hotel != null) {
                response.setName(hotel.getHotelName());
                profile = hotel;
            }
        }

        if (profile != null) {
            response.setDescription(profile.getDescription());
            response.setRating(profile.getRating() != null ? profile.getRating().doubleValue() : null);
            response.setPrice(profile.getPrice() != null ? profile.getPrice().intValue() : null);
            if (profile.getCity() != null && !profile.getCity().isBlank()) {
                response.setCity(profile.getCity().split("\\s*,\\s*")[0]);
            }
            if (user.getRole() == UserRole.ZOO_NURSE && profile.getServices() != null) {
                response.setServices(List.copyOf(profile.getServices()));
            } else {
                response.setServices(Collections.emptyList());
            }
        }

        return response;
    }
}