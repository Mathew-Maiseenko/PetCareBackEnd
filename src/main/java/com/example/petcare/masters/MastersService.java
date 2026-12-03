package com.example.petcare.masters;

import com.example.petcare.entity.User;
import com.example.petcare.entity.enums.UserRole;
import com.example.petcare.master.dto.MasterCardResponse;
import com.example.petcare.repository.UserRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class MastersService {
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public MasterCardResponse getMasterCard(UUID masterId) {
        User user = userRepository.findById(masterId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (user.getRole() != UserRole.ZOO_NURSE && user.getRole() != UserRole.ZOO_HOTEL) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "User is not a service provider");
        }
        return MasterCardResponse.from(user);
    }
}