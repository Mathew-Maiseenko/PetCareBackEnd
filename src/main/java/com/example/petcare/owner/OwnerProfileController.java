package com.example.petcare.owner;

import com.example.petcare.owner.dto.OwnerProfileResponse;
import com.example.petcare.owner.dto.OwnerProfileUpdateRequest;
import com.example.petcare.owner.dto.SuccessResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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

    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public SuccessResponse updateProfileMultipart(
            Authentication authentication,
            @RequestPart("data") OwnerProfileUpdateRequest request,
            @RequestPart(value = "avatar", required = false) MultipartFile avatar
    ) {
        UUID userId = (UUID) authentication.getPrincipal();
        ownerProfileService.updateOwnerProfileMultipart(userId, request, avatar);
        return new SuccessResponse(true);
    }
    @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public SuccessResponse updateProfileJson(
            Authentication authentication,
            @RequestBody OwnerProfileUpdateRequest request
    ) {
        UUID userId = (UUID) authentication.getPrincipal();
        ownerProfileService.updateOwnerProfileJson(userId, request);
        return new SuccessResponse(true);
    }
}