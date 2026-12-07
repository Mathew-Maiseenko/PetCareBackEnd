package com.example.petcare.calendar;

import com.example.petcare.calendar.dto.BusyDayResponse;
import com.example.petcare.calendar.dto.EventRequest;
import com.example.petcare.calendar.dto.EventResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class CalendarController {
    private final CalendarService calendarService;

    @GetMapping("/busy-days")
    public List<BusyDayResponse> getBusyDays(Authentication authentication, @RequestParam String from, @RequestParam String to) {
        UUID masterId = (UUID) authentication.getPrincipal();
        return calendarService.getBusyDays(masterId, from, to);
    }

    @GetMapping
    public List<EventResponse> getEvents(Authentication authentication, @RequestParam String date) {
        UUID masterId = (UUID) authentication.getPrincipal();
        return calendarService.getEventsByDate(masterId, date);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createEvent(Authentication authentication, @RequestBody EventRequest request) {
        UUID masterId = (UUID) authentication.getPrincipal();
        calendarService.createEvent(masterId, request);
    }
}
