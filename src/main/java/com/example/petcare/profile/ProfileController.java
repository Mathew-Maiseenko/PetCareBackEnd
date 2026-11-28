package com.example.petcare.profile;

import com.example.petcare.profile.dto.ProfileBasicUpdateRequest;
import com.example.petcare.profile.dto.ProfileDetailsUpdateRequest;
import com.example.petcare.profile.dto.ProfileResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping
    public ProfileResponse getProfile(Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        return profileService.getProfile(userId);
    }

    @PutMapping("/basic")
    public ProfileResponse updateBasic(
            Authentication authentication,
            @RequestPart("data") ProfileBasicUpdateRequest request,
            @RequestPart(value = "avatar", required = false) MultipartFile avatar
    ) {
        UUID userId = (UUID) authentication.getPrincipal();
        return profileService.updateBasic(userId, request, avatar);
    }

    @PutMapping("/details")
    public ProfileResponse updateDetails(
            Authentication authentication,
            @RequestBody ProfileDetailsUpdateRequest request
    ) {
        UUID userId = (UUID) authentication.getPrincipal();
        return profileService.updateDetails(userId, request);
    }
}