package com.example.petcare.client;

import com.example.petcare.client.dto.ClientProfileResponse;
import com.example.petcare.entity.User;
import com.example.petcare.entity.enums.UserRole;
import com.example.petcare.repository.PetRepository;
import com.example.petcare.repository.UserRepository;
import java.util.UUID;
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
}