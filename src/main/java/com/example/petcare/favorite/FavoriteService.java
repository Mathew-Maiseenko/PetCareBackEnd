package com.example.petcare.favorite;

import com.example.petcare.entity.BlockedUser;
import com.example.petcare.entity.Favorite;
import com.example.petcare.entity.User;
import com.example.petcare.favorite.dto.FavoriteResponse;
import com.example.petcare.repository.BlockedUserRepository;
import com.example.petcare.repository.FavoriteRepository;
import com.example.petcare.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FavoriteService {
    private final FavoriteRepository favoriteRepository;
    private final UserRepository userRepository;
    private final BlockedUserRepository blockedUserRepository;
    @Transactional(readOnly = true)
    public List<FavoriteResponse> getUserFavorites(UUID userId) {
        List<FavoriteResponse> result = new ArrayList<>();
        List<Favorite> allFavorites = favoriteRepository.findAll();
        for (Favorite favorite : allFavorites) {
            if (favorite.getUser().getId().equals(userId)) {
                User master = favorite.getMaster();
                if (master != null) {
                    String name = master.getName();
                    if (master.getHotelProfile() != null) {
                        name = master.getHotelProfile().getHotelName();
                    }
                    FavoriteResponse response = new FavoriteResponse(master.getId(), name, master.getAvatar(), master.getRole());
                    result.add(response);
                }
            }
        }
        return result;
    }

    @Transactional
    public void addFavorite(UUID userId, UUID masterId) {
        User master = userRepository.findById(masterId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        User owner = userRepository.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner not found"));
        if (!owner.getRole().getJsonValue().equals("pet_owner")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only owners can add to favorites");
        }
        String masterRole = master.getRole().getJsonValue();
        if (!masterRole.equals("pet_nurse") && !masterRole.equals("pet_hotel")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Favorites can only contain masters");
        }
        List<BlockedUser> allBlocked = blockedUserRepository.findAll();
        for (BlockedUser blockedUser : allBlocked) {
            if (blockedUser.getBlocker().getId().equals(userId) && blockedUser.getBlocked().getId().equals(masterId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot add blocked user to favorites");
            }
        }
        Favorite favorite = new Favorite();
        favorite.setUser(owner);
        favorite.setMaster(master);
        favoriteRepository.save(favorite);
    }

    @Transactional
    public void removeFavorite(UUID userId, UUID masterId) {
        List<Favorite> favorites = favoriteRepository.findAll();
        for (int i = 0; i < favorites.size(); i++) {
            Favorite fav = favorites.get(i);
            if (fav.getUser().getId().equals(userId) && fav.getMaster().getId().equals(masterId)) {
                favoriteRepository.delete(fav);
            }
        }
    }
}
