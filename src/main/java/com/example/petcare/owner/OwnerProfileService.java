package com.example.petcare.owner;

import com.example.petcare.entity.User;
import com.example.petcare.entity.enums.UserRole;
import com.example.petcare.owner.dto.OwnerProfileResponse;
import com.example.petcare.repository.UserRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class OwnerProfileService {
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public OwnerProfileResponse getOwnerProfile(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (user.getRole() != UserRole.PET_OWNER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access is only for pet owners");
        }
        return OwnerProfileResponse.from(user);
    }
}