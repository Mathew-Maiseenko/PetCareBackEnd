package com.example.petcare.master;

import com.example.petcare.master.dto.MasterResponse;
import com.example.petcare.master.dto.MasterSearchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
    @GetMapping
    public List<MasterSearchResponse> search(@RequestParam(required = false) String query, @RequestParam(required = false) String role, @RequestParam(required = false) Integer priceFrom, @RequestParam(required = false) Integer priceTo, @RequestParam(required = false) Integer experienceFrom, @RequestParam(required = false) Integer experienceTo, @RequestParam(required = false) Boolean education, @RequestParam(required = false) String sort,     @RequestParam(required = false) Boolean contract) {
        return masterService.searchMasters(query, role, priceFrom, priceTo, experienceFrom, experienceTo, education, contract, sort);
    }
}
