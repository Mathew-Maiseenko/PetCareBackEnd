package com.example.petcare.master;

import com.example.petcare.master.dto.MasterResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/masters")
@RequiredArgsConstructor
public class MasterController {
    private final MasterService masterService;
    @GetMapping("/recommended")
    public List<MasterResponse> getRecommended() {
        return masterService.getRecommendedMasters();
    }
}
