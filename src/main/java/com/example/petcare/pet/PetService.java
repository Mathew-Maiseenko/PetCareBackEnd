package com.example.petcare.pet;

import com.example.petcare.entity.Pet;
import com.example.petcare.entity.enums.UserRole;
import com.example.petcare.pet.dto.PetDetailsResponse;
import com.example.petcare.pet.dto.PetResponse;
import com.example.petcare.repository.PetRepository;
import com.example.petcare.repository.UserRepository;
import com.example.petcare.entity.User;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class PetService {
    private final PetRepository petRepository;
    private final UserRepository userRepository;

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
}