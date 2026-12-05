package com.example.petcare.profile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AvatarStorageService {

    private final Path avatarsDir;

    public AvatarStorageService(@Value("${app.upload.avatars-dir}") String avatarsDir) {
        this.avatarsDir = Paths.get(avatarsDir).toAbsolutePath().normalize();
    }

    public String saveAvatar(UUID userId, MultipartFile file) {
        String filename = userId + ".jpg";
        Path target = avatarsDir.resolve(filename);

        try {
            Files.createDirectories(avatarsDir);
            Files.deleteIfExists(target);
            file.transferTo(target);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Cannot save avatar");
        }

        return "/api/files/avatars/" + filename;
    }

    public Path resolveFile(String filename) {
        if (filename == null || filename.contains("..")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid filename");
        }
        Path file = avatarsDir.resolve(filename).normalize();
        if (!file.startsWith(avatarsDir) || !Files.isRegularFile(file)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Avatar not found");
        }
        return file;
    }

    public String savePetAvatar(UUID petId, MultipartFile file) {
        String filename = "pet_" + petId + ".jpg";
        Path target = avatarsDir.resolve(filename);
        try {
            Files.createDirectories(avatarsDir);
            Files.deleteIfExists(target);
            file.transferTo(target);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Cannot save pet avatar");
        }
        return "/api/files/avatars/" + filename;
    }
}