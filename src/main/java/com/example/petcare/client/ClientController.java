package com.example.petcare.client;

import com.example.petcare.client.dto.ClientPetDescriptionResponse;
import com.example.petcare.client.dto.ClientPetResponse;
import com.example.petcare.client.dto.ClientProfileResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/clients")
@RequiredArgsConstructor
public class ClientController {
    private final ClientService clientService;

    @GetMapping("/{id}")
    public ClientProfileResponse getClientProfile(Authentication authentication, @PathVariable UUID id) {
        UUID masterId = (UUID) authentication.getPrincipal();
        return clientService.getClientProfile(id, masterId);
    }

    @GetMapping("/{id}/pet")
    public List<ClientPetResponse> getClientPet(Authentication authentication, @PathVariable UUID id) {
        UUID masterId = (UUID) authentication.getPrincipal();
        return clientService.getClientPet(id, masterId);
    }


    @GetMapping("/{id}/pet/description")
    public ClientPetDescriptionResponse getClientPetDescription(Authentication authentication, @PathVariable UUID id) {
        UUID masterId = (UUID) authentication.getPrincipal();
        return clientService.getClientPetDescription(id, masterId);
    }
}