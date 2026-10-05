package com.example.petcare.auth;

import com.example.petcare.auth.dto.AuthResponse;
import com.example.petcare.auth.dto.AuthUserResponse;
import com.example.petcare.auth.dto.LoginRequest;
import com.example.petcare.auth.dto.RegisterRequest;
import com.example.petcare.entity.Pet;
import com.example.petcare.entity.PetOwner;
import com.example.petcare.entity.User;
import com.example.petcare.entity.ZooHotel;
import com.example.petcare.entity.ZooNurse;
import com.example.petcare.entity.enums.UserRole;
import com.example.petcare.repository.UserRepository;
import com.example.petcare.security.JwtService;
import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Set<String> ALLOWED_COUNTRIES = Set.of("Россия", "Беларусь");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String phone = validatePhone(request.getPhone(), request.getCountry());
        validateCountry(request.getCountry());

        if (userRepository.existsByTelephone(phone)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "User with this phone already exists");
        }

        User user = User.builder()
                .telephone(phone)
                .country(request.getCountry())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .build();

        switch (request.getRole()) {
            case PET_OWNER -> registerOwner(user, request);
            case ZOO_NURSE -> registerNurse(user, request);
            case ZOO_HOTEL -> registerHotel(user, request);
        }

        userRepository.save(user);
        return buildAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String phone = normalizePhone(request.getPhone());
        if (phone.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Phone is required");
        }

        User user = userRepository.findByTelephone(phone)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid phone or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid phone or password");
        }

        return buildAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthUserResponse getCurrentUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
        return AuthUserResponse.from(user);
    }

    private void registerOwner(User user, RegisterRequest request) {
        requireText(request.getName(), "name");
        requireText(request.getPetType(), "petType");
        requireText(request.getBreed(), "breed");
        if (request.getAge() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "age is required");
        }
        if (request.getHasVaccination() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "hasVaccination is required");
        }

        user.setName(request.getName().trim());

        PetOwner owner = PetOwner.builder().user(user).build();
        Pet pet = Pet.builder()
                .owner(owner)
                .petType(request.getPetType().trim())
                .breed(request.getBreed().trim())
                .age(request.getAge())
                .hasVaccination(request.getHasVaccination())
                .build();
        owner.getPets().add(pet);
        user.setOwnerProfile(owner);
    }

    private void registerNurse(User user, RegisterRequest request) {
        requireText(request.getName(), "name");
        if (request.getExperienceYears() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "experienceYears is required");
        }
        if (request.getCost() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "cost is required");
        }
        if (request.getHasEducation() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "hasEducation is required");
        }

        user.setName(request.getName().trim());

        ZooNurse nurse = ZooNurse.builder()
                .user(user)
                .experienceYears(request.getExperienceYears())
                .price(BigDecimal.valueOf(request.getCost()))
                .hasEducation(request.getHasEducation())
                .build();
        user.setNurseProfile(nurse);
    }

    private void registerHotel(User user, RegisterRequest request) {
        requireText(request.getHotelName(), "hotelName");
        requireText(request.getAddress(), "address");
        if (request.getWorksByContract() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "worksByContract is required");
        }

        ZooHotel hotel = ZooHotel.builder()
                .user(user)
                .hotelName(request.getHotelName().trim())
                .address(request.getAddress().trim())
                .worksByContract(request.getWorksByContract())
                .build();
        if (request.getCost() != null) {
            hotel.setPrice(BigDecimal.valueOf(request.getCost()));
        }
        user.setHotelProfile(hotel);
    }

    private AuthResponse buildAuthResponse(User user) {
        String token = jwtService.createToken(user.getId(), user.getRole());
        return new AuthResponse(token, AuthUserResponse.from(user));
    }

    private void validateCountry(String country) {
        if (country == null || !ALLOWED_COUNTRIES.contains(country)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "country must be Россия or Беларусь");
        }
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

    private void requireText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, field + " is required");
        }
    }

    private static String normalizePhone(String phone) {
        if (phone == null) {
            return "";
        }
        return phone.replaceAll("\\D", "");
    }
}