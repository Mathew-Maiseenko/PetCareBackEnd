package com.example.petcare.busy;

import com.example.petcare.busy.dto.BusyDayResponse;
import com.example.petcare.entity.Booking;
import com.example.petcare.entity.MasterEvent;
import com.example.petcare.entity.enums.BookingStatus;
import com.example.petcare.repository.BookingRepository;
import com.example.petcare.repository.MasterEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class BusyDaysService {
    private final MasterEventRepository eventRepository;
    private final BookingRepository bookingRepository;

    @Transactional(readOnly = true)
    public List<BusyDayResponse> getMasterBusyDays(UUID masterId, String from, String to) {
        List<BusyDayResponse> busyDays = new ArrayList<>();
        List<MasterEvent> allEvents = eventRepository.findAll();
        for (MasterEvent event : allEvents) {
            if (event.getMaster() != null && event.getMaster().getId().equals(masterId)) {
                String date = event.getDate().toString();
                LocalDate eventDate = LocalDate.parse(date);
                LocalDate fromDate = LocalDate.parse(from);
                LocalDate toDate = LocalDate.parse(to);
                if (!eventDate.isBefore(fromDate) && !eventDate.isAfter(toDate)) {
                    boolean exists = false;
                    for (BusyDayResponse bd : busyDays) {
                        if (bd.getDate().equals(date)) {
                            exists = true;
                            break;
                        }
                    }
                    if (!exists) {
                        busyDays.add(new BusyDayResponse(date));
                    }
                }
            }
        }
        List<Booking> allBookings = bookingRepository.findAll();
        for (Booking booking : allBookings) {
            if (booking.getMaster() != null && booking.getMaster().getId().equals(masterId) && booking.getStatus() == BookingStatus.PENDING) {
                String date = booking.getDate().toString();
                LocalDate eventDate = LocalDate.parse(date);
                LocalDate fromDate = LocalDate.parse(from);
                LocalDate toDate = LocalDate.parse(to);
                if (!eventDate.isBefore(fromDate) && !eventDate.isAfter(toDate)) {
                    boolean exists = false;
                    for (BusyDayResponse bd : busyDays) {
                        if (bd.getDate().equals(date)) {
                            exists = true;
                            break;
                        }
                    }
                    if (!exists) {
                        busyDays.add(new BusyDayResponse(date));
                    }
                }
            }
        }
        return busyDays;
    }
}
