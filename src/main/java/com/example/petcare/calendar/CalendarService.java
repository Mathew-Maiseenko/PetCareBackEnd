package com.example.petcare.calendar;

import com.example.petcare.calendar.dto.BusyDayResponse;
import com.example.petcare.calendar.dto.EventRequest;
import com.example.petcare.calendar.dto.EventResponse;
import com.example.petcare.entity.MasterEvent;
import com.example.petcare.entity.User;
import com.example.petcare.repository.MasterEventRepository;
import com.example.petcare.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CalendarService {
    private final MasterEventRepository eventRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<BusyDayResponse> getBusyDays(UUID masterId, String from, String to) {
        List<BusyDayResponse> result = new ArrayList<>();
        List<MasterEvent> allEvents = eventRepository.findAll();
        LocalDate fromDate = LocalDate.parse(from);
        LocalDate toDate = LocalDate.parse(to);
        for (MasterEvent event : allEvents) {
            if (event.getMaster() != null && event.getMaster().getId().equals(masterId)) {
                LocalDate eventDate = event.getDate();
                if (!eventDate.isBefore(fromDate) && !eventDate.isAfter(toDate)) {
                    String dateStr = eventDate.toString();
                    boolean exists = false;
                    for (BusyDayResponse bd : result) {
                        if (bd.getDate().equals(dateStr)) {
                            exists = true;
                            break;
                        }
                    }
                    if (!exists) {
                        result.add(new BusyDayResponse(dateStr));
                    }
                }
            }
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<EventResponse> getEventsByDate(UUID masterId, String dateStr) {
        List<EventResponse> result = new ArrayList<>();
        List<MasterEvent> allEvents = eventRepository.findAll();
        for (MasterEvent event : allEvents) {
            if (event.getMaster() != null && event.getMaster().getId().equals(masterId)) {
                if (event.getDate().toString().equals(dateStr)) {
                    String startStr = "";
                    if (event.getStartTime() != null) {
                        startStr = event.getStartTime().toString();
                    }
                    String endStr = "";
                    if (event.getEndTime() != null) {
                        endStr = event.getEndTime().toString();
                    }
                    result.add(new EventResponse(event.getId(), dateStr, event.isAllDay(), startStr, endStr, event.getTitle()));
                }
            }
        }
        return result;
    }

    @Transactional
    public void createEvent(UUID masterId, EventRequest request) {
        User master = userRepository.findById(masterId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Master not found"));
        MasterEvent event = new MasterEvent();
        event.setMaster(master);
        event.setDate(LocalDate.parse(request.getDate()));
        event.setAllDay(request.getAllDay());
        if (request.getStartTime() != null && !request.getStartTime().isEmpty()) {
            event.setStartTime(LocalTime.parse(request.getStartTime()));
        }
        if (request.getEndTime() != null && !request.getEndTime().isEmpty()) {
            event.setEndTime(LocalTime.parse(request.getEndTime()));
        }
        event.setTitle(request.getTitle());
        eventRepository.save(event);
    }
}
