package com.example.petcare.profile;

import java.nio.file.Path;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/files/avatars")
@RequiredArgsConstructor
public class AvatarFileController {

    private final AvatarStorageService avatarStorageService;

    @GetMapping("/{filename}")
    public ResponseEntity<FileSystemResource> getAvatar(@PathVariable String filename) {
        Path file = avatarStorageService.resolveFile(filename);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(new FileSystemResource(file));
    }
}