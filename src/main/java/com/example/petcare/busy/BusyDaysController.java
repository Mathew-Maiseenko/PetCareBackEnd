package com.example.petcare.busy;

import com.example.petcare.busy.dto.BusyDayResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/masters")
@RequiredArgsConstructor
public class BusyDaysController {

    private final BusyDaysService busyDaysService;

    @GetMapping("/{id}/busy-days")
    public List<BusyDayResponse> getBusyDays(@PathVariable UUID id, @RequestParam String from, @RequestParam String to) {
        return busyDaysService.getMasterBusyDays(id, from, to);
    }
}