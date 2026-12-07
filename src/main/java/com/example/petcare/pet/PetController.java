package com.example.petcare.pet;

import com.example.petcare.owner.dto.SuccessResponse;
import com.example.petcare.pet.dto.*;

import java.util.List;
import java.util.UUID;

import com.example.petcare.profile.AvatarStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/pets")
@RequiredArgsConstructor
public class PetController {
    private final PetService petService;
    private final PetActionService petActionService;
    private final PetBreedService petBreedService;
    private final PetCharacteristicService petCharacteristicService;
    private final AvatarStorageService avatarStorageService;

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
    public SuccessResponse updatePet(Authentication authentication, @PathVariable UUID id, @RequestBody PetRequest request) {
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

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PetCreateResponse createPet(Authentication authentication, @RequestBody PetRequest request) {
        UUID userId = (UUID) authentication.getPrincipal();
        return petService.createPet(userId, request);
    }

    @GetMapping("/actions")
    public PetActionsResponse getActions() {
        return petActionService.getAvailableActions();
    }

    @GetMapping("/breeds")
    public List<PetBreedResponse> getBreeds(@RequestParam(required = false) String query) {
        return petBreedService.getBreeds(query);
    }

    @GetMapping("/characteristics")
    public List<PetCharacteristicResponse> getCharacteristics() {
        return petCharacteristicService.getAllCharacteristics();
    }

    @PostMapping(value = "/upload-avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ImageUploadResponse uploadAvatar(@RequestParam("file") MultipartFile file, @RequestParam(value = "petId", required = false) UUID petId) {
        UUID fileId = petId != null ? petId : UUID.randomUUID();
        String imageUrl = avatarStorageService.savePetAvatar(fileId, file);
        return new ImageUploadResponse(imageUrl);
    }

    @PutMapping("/{id}/characteristics")
    public SuccessResponse updateCharacteristics(Authentication authentication, @PathVariable UUID id, @RequestBody PetRequest request) {
        UUID userId = (UUID) authentication.getPrincipal();
        petService.updatePetCharacteristics(id, userId, request);
        return new SuccessResponse(true);
    }

    @PutMapping("/{id}/description")
    public SuccessResponse updateDescription(Authentication authentication, @PathVariable UUID id, @RequestBody PetRequest request) {
        UUID userId = (UUID) authentication.getPrincipal();
        petService.updatePetDescription(id, userId, request);
        return new SuccessResponse(true);
    }

    @GetMapping("/{id}/emergency-actions")
    public List<PetActionResponse> getEmergencyActions(Authentication authentication, @PathVariable UUID id) {
        UUID userId = (UUID) authentication.getPrincipal();
        return petService.getPetEmergencyActions(id, userId);
    }
}