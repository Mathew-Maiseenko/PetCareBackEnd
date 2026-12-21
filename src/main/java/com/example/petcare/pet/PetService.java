package com.example.petcare.pet;

import com.example.petcare.entity.*;
import com.example.petcare.entity.enums.UserRole;
import com.example.petcare.pet.dto.*;
import com.example.petcare.profile.AvatarStorageService;
import com.example.petcare.repository.PetActionRepository;
import com.example.petcare.repository.PetCharacteristicRepository;
import com.example.petcare.repository.PetRepository;
import com.example.petcare.repository.UserRepository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class PetService {
    private final PetRepository petRepository;
    private final UserRepository userRepository;
    private final PetCharacteristicRepository petCharacteristicRepository;
    private final PetActionRepository petActionRepository;
    private final AvatarStorageService avatarStorageService;

    @Transactional(readOnly = true)
    public List<PetResponse> getMyPets(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (user.getRole() != UserRole.PET_OWNER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access is only for pet owners");
        }
        return petRepository.findByOwnerUserId(userId).stream()
                .map(PetResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PetDetailsResponse getPetDetails(UUID petId, UUID userId) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pet not found"));
        if (pet.getOwner() == null || pet.getOwner().getUserId() == null
                || !pet.getOwner().getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You don't have access to this pet");
        }
        return PetDetailsResponse.from(pet);
    }

    @Transactional
    public void updatePet(UUID petId, UUID userId, PetRequest request) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pet not found"));
        if (pet.getOwner() == null || pet.getOwner().getUserId() == null
                || !pet.getOwner().getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You don't have access to this pet");
        }
        if (request.getName() != null) {
            pet.setName(request.getName().trim());
        }
        if (request.getBreed() != null && !request.getBreed().isBlank()) {
            pet.setBreed(request.getBreed().trim());
        }
        if (request.getGender() != null) {
            pet.setGender(request.getGender());
        }
        if (request.getAge() != null) {
            pet.setAge(request.getAge());
        }
        if (request.getDescription() != null) {
            pet.setDescription(request.getDescription());
        }
        if (request.getPetType() != null && !request.getPetType().isBlank()) {
            pet.setPetType(request.getPetType().trim());
        }
        if (request.getIsSterilized() != null) {
            pet.setSterilized(request.getIsSterilized());
        }
        if (request.getCharacteristics() != null) {
            pet.getEmergencyActions().clear();
            if (!request.getCharacteristics().isEmpty()) {
                List<PetAction> newActions = petActionRepository.findAllById(request.getCharacteristics());
                pet.getEmergencyActions().addAll(newActions);
            }
        }
        if (request.getAvatar() != null && !request.getAvatar().isBlank()) {
            pet.setAvatar(request.getAvatar().trim());
        }
        petRepository.save(pet);
    }

    @Transactional
    public void deletePet(UUID petId, UUID userId) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pet not found"));
        if (pet.getOwner() == null || pet.getOwner().getUserId() == null
                || !pet.getOwner().getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You don't have access to this pet");
        }
        petRepository.delete(pet);
    }

    @Transactional
    public PetCreateResponse createPet(UUID userId, PetRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (user.getRole() != UserRole.PET_OWNER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only pet owners can add pets");
        }
        PetOwner owner = user.getOwnerProfile();
        if (owner == null) {
            owner = PetOwner.builder().user(user).build();
            user.setOwnerProfile(owner);
        }
        Pet pet = Pet.builder().owner(owner).name(request.getName()).avatar(request.getAvatar())
                .breed(request.getBreed() != null ? request.getBreed() : "Unknown")
                .petType(request.getPetType() != null ? request.getPetType() : "Unknown")
                .gender(request.getGender()).age(request.getAge() != null ? request.getAge() : 0)
                .description(request.getDescription()).isSterilized(request.getIsSterilized() != null ? request.getIsSterilized() : false)
                .hasVaccination(false).build();
        if (request.getCharacteristics() != null && !request.getCharacteristics().isEmpty()) {
            List<PetCharacteristic> chars = petCharacteristicRepository.findAllById(request.getCharacteristics());
            pet.setCharacteristics(chars);
        }
        petRepository.save(pet);
        return new PetCreateResponse(pet.getId().toString(), true);
    }

    @Transactional
    public void updatePetCharacteristics(UUID petId, UUID userId, PetRequest request) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pet not found"));
        if (pet.getOwner() == null || pet.getOwner().getUserId() == null
                || !pet.getOwner().getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You don't have access to this pet");
        }
        pet.getCharacteristics().clear();
        if (request.getCharacteristics() != null && !request.getCharacteristics().isEmpty()) {
            List<PetCharacteristic> newChars = petCharacteristicRepository.findAllById(request.getCharacteristics());
            pet.getCharacteristics().addAll(newChars);
        }
        petRepository.save(pet);
    }

    @Transactional
    public void updatePetDescription(UUID petId, UUID userId, PetRequest request) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pet not found"));
        if (pet.getOwner() == null || pet.getOwner().getUserId() == null
                || !pet.getOwner().getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You don't have access to this pet");
        }
        if (request.getDescription() != null) {
            pet.setDescription(request.getDescription().trim());
        }
        petRepository.save(pet);
    }

    @Transactional(readOnly = true)
    public List<PetActionResponse> getPetEmergencyActions(UUID petId, UUID userId) {
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pet not found"));
        if (pet.getOwner() == null || pet.getOwner().getUserId() == null
                || !pet.getOwner().getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You don't have access to this pet");
        }
        return pet.getEmergencyActions().stream().map(PetActionResponse::from).collect(Collectors.toList());
    }
}