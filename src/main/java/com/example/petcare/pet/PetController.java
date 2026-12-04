package com.example.petcare.pet;

import com.example.petcare.pet.dto.PetDetailsResponse;
import com.example.petcare.pet.dto.PetResponse;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}