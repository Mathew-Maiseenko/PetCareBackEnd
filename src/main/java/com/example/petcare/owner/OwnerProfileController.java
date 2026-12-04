package com.example.petcare.owner;

import com.example.petcare.owner.dto.OwnerProfileResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/owner/profile")
@RequiredArgsConstructor
public class OwnerProfileController {
    private final OwnerProfileService ownerProfileService;

    @GetMapping
    public OwnerProfileResponse getProfile(Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        return ownerProfileService.getOwnerProfile(userId);
    }
}