package com.example.petcare.client;

import com.example.petcare.client.dto.ClientPetDescriptionResponse;
import com.example.petcare.client.dto.ClientPetResponse;
import com.example.petcare.client.dto.ClientProfileResponse;
import com.example.petcare.entity.Pet;
import com.example.petcare.entity.PetAction;
import com.example.petcare.entity.PetCharacteristic;
import com.example.petcare.entity.User;
import com.example.petcare.entity.enums.UserRole;
import com.example.petcare.repository.PetRepository;
import com.example.petcare.repository.UserRepository;

import java.util.List;
import java.util.Collections;
import java.util.UUID;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ClientService {
    private final UserRepository userRepository;
    private final PetRepository petRepository;

    @Transactional(readOnly = true)
    public ClientProfileResponse getClientProfile(UUID clientId, UUID masterId) {
        User client = userRepository.findById(clientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client not found"));

        if (client.getRole() != UserRole.PET_OWNER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User is not a pet owner");
        }
        ClientProfileResponse response = new ClientProfileResponse();
        response.setId(client.getId().toString());
        response.setName(client.getName());
        response.setAvatar(client.getAvatar());
        response.setPhone(client.getTelephone());
        response.setBlocked(false);
        return response;
    }

    @Transactional(readOnly = true)
    public List<ClientPetResponse> getClientPet(UUID clientId, UUID masterId) {
        User client = userRepository.findById(clientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client not found"));

        if (client.getRole() != UserRole.PET_OWNER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User is not a pet owner");
        }
        List<Pet> pets = petRepository.findByOwnerUserId(clientId);
        if (pets.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Client has no pets");
        }
        return pets.stream()
                .map(this::mapToClientPetResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ClientPetDescriptionResponse getClientPetDescription(UUID clientId, UUID masterId) {
        User client = userRepository.findById(clientId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client not found"));
        if (client.getRole() != UserRole.PET_OWNER) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User is not a pet owner");
        }
        Pet pet = petRepository.findByOwnerUserId(clientId).stream().findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client has no pets"));

        ClientPetDescriptionResponse response = new ClientPetDescriptionResponse();
        response.setDescription(pet.getDescription() != null ? pet.getDescription() : "");
        if (pet.getEmergencyActions() != null && !pet.getEmergencyActions().isEmpty()) {
            response.setCharacteristics(pet.getEmergencyActions().stream()
                            .map(PetAction::getTitle).collect(Collectors.toList()));
        } else {
            response.setCharacteristics(Collections.emptyList());
        }
        return response;
    }

    private ClientPetResponse mapToClientPetResponse(Pet pet) {
        ClientPetResponse response = new ClientPetResponse();
        response.setId(pet.getId().toString());
        response.setName(pet.getName());
        response.setBreed(pet.getBreed());
        response.setGender(pet.getGender() != null ? pet.getGender().name() : null);
        response.setType(pet.getPetType());
        response.setAge(pet.getAge());
        response.setSterilized(pet.isSterilized());
        response.setDescription(pet.getDescription());
        response.setAvatar(pet.getAvatar());
        response.setEmergencyActions(
                pet.getEmergencyActions() != null
                        ? pet.getEmergencyActions().stream()
                        .map(PetAction::getTitle)
                        .collect(Collectors.toList())
                        : Collections.emptyList()
        );
        return response;
    }
}