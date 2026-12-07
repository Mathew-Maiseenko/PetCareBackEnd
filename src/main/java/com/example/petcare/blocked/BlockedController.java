package com.example.petcare.blocked;

import com.example.petcare.blocked.dto.BlockedResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/blocked")
@RequiredArgsConstructor
public class BlockedController {
    private final BlockedService blockedService;
    @GetMapping
    public List<BlockedResponse> getBlocked(Authentication authentication) {
        UUID userId = (UUID) authentication.getPrincipal();
        return blockedService.getBlockedUsers(userId);
    }
    @PostMapping
    public void blockUser(Authentication authentication, @RequestBody Map<String, String> body) {
        UUID userId = (UUID) authentication.getPrincipal();
        UUID blockedId = UUID.fromString(body.get("blockedId"));
        blockedService.blockUser(userId, blockedId);
    }

    @DeleteMapping("/{blockedId}")
    public void unblockUser(Authentication authentication, @PathVariable UUID blockedId) {
        UUID userId = (UUID) authentication.getPrincipal();
        blockedService.unblockUser(userId, blockedId);
    }
}
