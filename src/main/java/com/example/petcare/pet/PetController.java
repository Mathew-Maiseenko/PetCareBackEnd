package com.example.petcare.pet;

import com.example.petcare.owner.dto.SuccessResponse;
import com.example.petcare.pet.dto.PetDetailsResponse;
import com.example.petcare.pet.dto.PetResponse;
import java.util.List;
import java.util.UUID;

import com.example.petcare.pet.dto.PetUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pets")
@RequiredArgsConstructor
public class PetController {
    private final PetService petService;

    @GetMapping
    public List<PetResponse> getMyPets(Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        return petService.getMyPets(userId);
    }

    @GetMapping("/{id}")
    public PetDetailsResponse getPetDetails(Authentication authentication, @PathVariable UUID id) {
        UUID userId = (UUID) authentication.getPrincipal();
        return petService.getPetDetails(id, userId);
    }

    @PutMapping("/{id}")
    public SuccessResponse updatePet(Authentication authentication, @PathVariable UUID id, @RequestBody PetUpdateRequest request) {
        UUID userId = (UUID) authentication.getPrincipal();
        petService.updatePet(id, userId, request);
        return new SuccessResponse(true);
    }

    @DeleteMapping("/{id}")
    public SuccessResponse deletePet(Authentication authentication, @PathVariable UUID id) {
        UUID userId = (UUID) authentication.getPrincipal();
        petService.deletePet(id, userId);
        return new SuccessResponse(true);
    }
}