package com.example.petcare.favorite;

import com.example.petcare.favorite.dto.FavoriteRequest;
import com.example.petcare.favorite.dto.FavoriteResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {
    private final FavoriteService favoriteService;
    @GetMapping
    public List<FavoriteResponse> getFavorites (Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        return favoriteService.getUserFavorites(userId);
    }
    @PostMapping
    public void addFavorite(Authentication authentication, @RequestBody FavoriteRequest request) {
        UUID userId = (UUID) authentication.getPrincipal();
        favoriteService.addFavorite(userId, request.getMasterId());
    }

    @DeleteMapping("/{masterId}")
    public void removeFavorite(Authentication authentication, @PathVariable UUID masterId) {
        UUID userId = (UUID) authentication.getPrincipal();
        favoriteService.removeFavorite(userId, masterId);
    }
}
