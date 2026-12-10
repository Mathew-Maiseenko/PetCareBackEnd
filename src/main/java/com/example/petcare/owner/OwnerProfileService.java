package com.example.petcare.owner;

import com.example.petcare.entity.User;
import com.example.petcare.entity.enums.UserRole;
import com.example.petcare.owner.dto.OwnerProfileResponse;
import com.example.petcare.owner.dto.OwnerProfileUpdateRequest;
import com.example.petcare.profile.AvatarStorageService;
import com.example.petcare.repository.UserRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class OwnerProfileService {
    private final UserRepository userRepository;
    private final AvatarStorageService avatarStorageService;

    @Transactional(readOnly = true)
    public OwnerProfileResponse getOwnerProfile(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (user.getRole() != UserRole.PET_OWNER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access is only for pet owners");
        }
        return OwnerProfileResponse.from(user);
    }

    @Transactional
    public void updateOwnerProfileMultipart(UUID userId, OwnerProfileUpdateRequest request, MultipartFile avatar) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (user.getRole() != UserRole.PET_OWNER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access is only for pet owners");
        }

        if (request.getName() != null && !request.getName().isBlank()) {
            user.setName(request.getName().trim());
        }
        if (request.getPhone() != null && !request.getPhone().isBlank()) {
            user.setTelephone(request.getPhone().trim());
        }

        if (avatar != null && !avatar.isEmpty()) {
            user.setAvatar(avatarStorageService.saveAvatar(user.getId(), avatar));
        }
        userRepository.save(user);
    }

    @Transactional
    public void updateOwnerProfileJson(UUID userId, OwnerProfileUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (user.getRole() != UserRole.PET_OWNER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access is only for pet owners");
        }
        if (request.getName() != null && !request.getName().isBlank()) {
            user.setName(request.getName().trim());
        }
        if (request.getPhone() != null && !request.getPhone().isBlank()) {
            user.setTelephone(request.getPhone().trim());
        }
        if (request.getAvatar() != null && !request.getAvatar().isBlank()) {
            user.setAvatar(request.getAvatar().trim());
        }

        userRepository.save(user);
    }
}