package com.example.petcare.profile;

import com.example.petcare.entity.User;
import com.example.petcare.entity.ZooHotel;
import com.example.petcare.entity.ZooNurse;
import com.example.petcare.entity.enums.UserRole;
import com.example.petcare.profile.dto.ProfileBasicUpdateRequest;
import com.example.petcare.profile.dto.ProfileDetailsUpdateRequest;
import com.example.petcare.profile.dto.ProfileResponse;
import com.example.petcare.repository.UserRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository userRepository;
    private final AvatarStorageService avatarStorageService;

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return ProfileResponse.from(user);
    }

    @Transactional
    public ProfileResponse updateBasic(UUID userId, ProfileBasicUpdateRequest request, MultipartFile avatar) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (user.getRole() != UserRole.ZOO_NURSE && user.getRole() != UserRole.ZOO_HOTEL) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Profile update is only for service providers");
        }

        String firstName = requireText(request.getFirstName(), "firstName");
        String phone = validatePhone(request.getPhone(), user.getCountry());

        userRepository.findByTelephone(phone).ifPresent(other -> {
            if (!other.getId().equals(userId)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "User with this phone already exists");
            }
        });

        user.setTelephone(phone);
        if (request.getBirthDate() != null && !request.getBirthDate().isBlank()) {
            user.setBirthDate(request.getBirthDate().trim());
        }

        if (avatar != null && !avatar.isEmpty()) {
            user.setAvatar(avatarStorageService.saveAvatar(user.getId(), avatar));
        }

        if (user.getRole() == UserRole.ZOO_NURSE) {
            user.setName(firstName);
        } else {
            ZooHotel hotel = user.getHotelProfile();
            hotel.setHotelName(firstName);
            user.setName(firstName);
        }

        userRepository.save(user);
        return ProfileResponse.from(user);
    }

    @Transactional
    public ProfileResponse updateDetails(UUID userId, ProfileDetailsUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (user.getRole() != UserRole.ZOO_NURSE && user.getRole() != UserRole.ZOO_HOTEL) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Profile update is only for service providers");
        }

        String fullDescription = requireText(request.getFullDescription(), "fullDescription");
        List<String> cities = trimList(request.getWorkCities());
        if (cities.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "workCities is required");
        }

        String cityLine = String.join(", ", cities);

        if (user.getRole() == UserRole.ZOO_NURSE) {
            ZooNurse nurse = user.getNurseProfile();
            nurse.setCity(cityLine);
            nurse.setDescription(fullDescription);
            nurse.getServices().clear();
            nurse.getServices().addAll(trimList(request.getServices()));
        } else {
            ZooHotel hotel = user.getHotelProfile();
            hotel.setCity(cityLine);
            hotel.setDescription(fullDescription);
        }

        userRepository.save(user);
        return ProfileResponse.from(user);
    }

    private String validatePhone(String phone, String country) {
        String digits = normalizePhone(phone);
        if (digits.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "phone is required");
        }
        if ("Беларусь".equals(country)) {
            if (digits.length() != 12 || !digits.startsWith("375")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Belarus phone");
            }
        } else {
            if (digits.length() != 11 || !digits.startsWith("7")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid Russia phone");
            }
        }
        return digits;
    }

    private static String normalizePhone(String phone) {
        if (phone == null) {
            return "";
        }
        return phone.replaceAll("\\D", "");
    }

    private static List<String> trimList(List<String> values) {
        List<String> result = new ArrayList<>();
        if (values == null) {
            return result;
        }
        for (String value : values) {
            if (value == null) {
                continue;
            }
            String trimmed = value.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result;
    }

    private String requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " is required");
        }
        return value.trim();
    }
}