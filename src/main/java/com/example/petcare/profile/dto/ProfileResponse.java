package com.example.petcare.profile.dto;

import com.example.petcare.entity.BaseServiceRoleProfile;
import com.example.petcare.entity.User;
import com.example.petcare.entity.ZooHotel;
import com.example.petcare.entity.ZooNurse;
import com.example.petcare.entity.enums.UserRole;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ProfileResponse {

    private UserRole role;
    private String phone;
    private String country;

    private String name;
    private String firstName;
    private String birthDate;
    private String avatarUri;

    private String description;
    private String fullDescription;
    private Double rating;
    private Integer reviewsCount;
    private List<String> services;
    private List<String> workCities;
    private Integer priceFrom;
    private Integer experienceYears;
    private Boolean hasEducation;

    private String hotelName;
    private String address;
    private Boolean worksByContract;

    public static ProfileResponse from(User user) {
        ProfileResponse response = new ProfileResponse();
        response.setRole(user.getRole());
        response.setPhone(user.getTelephone());
        response.setCountry(user.getCountry());
        response.setAvatarUri(user.getAvatar());
        String birthDate = user.getBirthDate() != null ? user.getBirthDate() : "";
        response.setBirthDate(birthDate);

        switch (user.getRole()) {
            case ZOO_HOTEL -> fillHotel(user, response);
            case ZOO_NURSE -> fillNurse(user, response);
            case PET_OWNER -> fillOwner(user, response);
        }

        return response;
    }

    private static void fillOwner(User user, ProfileResponse response) {
        String name = user.getName() != null ? user.getName() : "";
        response.setName(name);
        response.setFirstName(name);
    }

    private static void fillNurse(User user, ProfileResponse response) {
        String name = user.getName() != null ? user.getName() : "";
        response.setName(name);
        response.setFirstName(name);

        ZooNurse nurse = user.getNurseProfile();
        if (nurse == null) {
            return;
        }

        fillServiceProfile(nurse, response);
        response.setHasEducation(nurse.isHasEducation());
    }

    private static void fillHotel(User user, ProfileResponse response) {
        ZooHotel hotel = user.getHotelProfile();
        if (hotel == null) {
            return;
        }

        response.setName(hotel.getHotelName());
        response.setFirstName(hotel.getHotelName());
        response.setHotelName(hotel.getHotelName());
        response.setAddress(hotel.getAddress());
        response.setWorksByContract(hotel.isWorksByContract());
        fillServiceProfile(hotel, response);
    }

    private static void fillServiceProfile(BaseServiceRoleProfile profile, ProfileResponse response) {
        if (profile.getDescription() != null && !profile.getDescription().isBlank()) {
            String full = profile.getDescription();
            response.setFullDescription(full);
            response.setDescription(shortDescription(full));
        }
        response.setRating(toDouble(profile.getRating()));
        response.setReviewsCount(profile.getReviewsCount());
        if (profile.getServices() == null || profile.getServices().isEmpty()) {
            response.setServices(Collections.emptyList());
        } else {
            response.setServices(List.copyOf(profile.getServices()));
        }
        response.setWorkCities(workCities(profile.getCity()));
        response.setPriceFrom(priceFrom(profile.getPrice()));
        response.setExperienceYears(profile.getExperienceYears());
    }

    private static List<String> workCities(String city) {
        if (city == null || city.isBlank()) {
            return Collections.emptyList();
        }
        return List.of(city.split("\\s*,\\s*"));
    }

    private static Integer priceFrom(BigDecimal price) {
        if (price == null) {
            return null;
        }
        return price.intValue();
    }

    private static Double toDouble(BigDecimal value) {
        if (value == null) {
            return null;
        }
        return value.doubleValue();
    }

    private static String shortDescription(String text) {
        if (text.length() <= 120) {
            return text;
        }
        return text.substring(0, 120) + "..";
    }
}