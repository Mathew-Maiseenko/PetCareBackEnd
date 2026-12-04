package com.example.petcare.owner.dto;

import com.example.petcare.entity.User;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class OwnerProfileResponse {
    private String id;
    private String name;
    private String avatar;
    private String phone;

    public static OwnerProfileResponse from(User user) {
        OwnerProfileResponse response = new OwnerProfileResponse();
        response.setId(user.getId().toString());
        response.setName(user.getName());
        response.setAvatar(user.getAvatar());
        response.setPhone(user.getTelephone());
        return response;
    }
}