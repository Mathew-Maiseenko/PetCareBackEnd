package com.example.petcare.blocked;

import com.example.petcare.banner.dto.BannerResponse;
import com.example.petcare.blocked.dto.BlockedResponse;
import com.example.petcare.entity.BlockedUser;
import com.example.petcare.entity.Favorite;
import com.example.petcare.entity.User;
import com.example.petcare.repository.BlockedUserRepository;
import com.example.petcare.repository.FavoriteRepository;
import com.example.petcare.repository.UserRepository;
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
public class BlockedService {
    private final BlockedUserRepository blockedUserRepository;
    private final UserRepository userRepository;
    private final FavoriteRepository favoriteRepository;
    @Transactional(readOnly = true)
    public List<BlockedResponse> getBlockedUsers(UUID userId) {
        List<BlockedResponse> result = new ArrayList<>();
        List<BlockedUser> allBlocked = blockedUserRepository.findAll();
        for (BlockedUser blockedUser : allBlocked) {
            if (blockedUser.getBlocker().getId().equals(userId)) {
                User user = blockedUser.getBlocked();
                if (user != null) {
                    String name = user.getName();
                    if (user.getHotelProfile() != null) {
                        name = user.getHotelProfile().getHotelName();
                    }
                    BlockedResponse response = new BlockedResponse(user.getId(), name, user.getAvatar(), user.getRole());
                    result.add(response);
                }
            }
        }
        return result;
    }

    @Transactional
    public void blockUser(UUID userId, UUID blockedId) {
        User blockedUser = userRepository.findById(blockedId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        User blocker = userRepository.findById(userId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Blocker not found"));
        String blockerRole = blocker.getRole().getJsonValue();
        String blockedRole = blockedUser.getRole().getJsonValue();
        if (blockerRole.equals("pet_owner") && blockedRole.equals("pet_owner")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Owner cannot block another Owner");
        }
        if ((blockerRole.equals("pet_nurse") || blockerRole.equals("pet_hotel")) && (blockedRole.equals("pet_nurse") || blockedRole.equals("pet_hotel"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Master cannot block another Master");
        }
        List<Favorite> allFavorites = favoriteRepository.findAll();
        for (Favorite favorite : allFavorites) {
            if (favorite.getUser().getId().equals(userId) && favorite.getMaster().getId().equals(blockedId)) {
                favoriteRepository.delete(favorite);
            }
        }
        BlockedUser block = new BlockedUser();
        block.setBlocker(blocker);
        block.setBlocked(blockedUser);
        blockedUserRepository.save(block);
    }

    @Transactional
    public void unblockUser(UUID userId, UUID blockedId) {
        List<BlockedUser> allBlocked = blockedUserRepository.findAll();
        for (int i = 0; i < allBlocked.size(); i++) {
            BlockedUser block = allBlocked.get(i);
            if (block.getBlocker().getId().equals(userId) && block.getBlocked().getId().equals(blockedId)) {
                blockedUserRepository.delete(block);
            }
        }
    }
}
