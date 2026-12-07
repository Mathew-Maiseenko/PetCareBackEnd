package com.example.petcare.masters;

import com.example.petcare.master.dto.MasterCardResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/masters")
@RequiredArgsConstructor
public class MastersController {
    private final MastersService masterService;

    @GetMapping("/{id}")
    public MasterCardResponse getMasterCard(@PathVariable UUID id) {
        return masterService.getMasterCard(id);
    }
}