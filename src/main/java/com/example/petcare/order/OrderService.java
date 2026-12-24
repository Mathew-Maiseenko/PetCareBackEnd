package com.example.petcare.order;

import com.example.petcare.entity.Booking;
import com.example.petcare.entity.enums.BookingStatus;
import com.example.petcare.order.dto.OrderResponse;
import com.example.petcare.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final BookingRepository bookingRepository;

    @Transactional(readOnly = true)
    public List<OrderResponse> getMasterOrders(UUID masterId) {
        List<OrderResponse> result = new ArrayList<>();
        List<Booking> allBooking = bookingRepository.findAll();
        for (Booking booking : allBooking) {
            if (booking.getMaster() != null && booking.getMaster().getId().equals(masterId)) {
                UUID clientId = null;
                if (booking.getOwner() != null) {
                    clientId = booking.getOwner().getUser().getId();
                }

                String clientName = "Unknown";
                String clientAvatar = null;
                if (booking.getOwner() != null) {
                    clientName = booking.getOwner().getUser().getName();
                    clientAvatar = booking.getOwner().getUser().getAvatar();
                }

                String dateStr = "";
                if (booking.getDate() != null) {
                    dateStr = booking.getDate().toString();
                }

                String statusStr = "PENDING";
                if (booking.getStatus() != null) {
                    statusStr = booking.getStatus().name();
                }

                String startTimeStr = "";
                if (booking.getStartTime() != null) {
                    startTimeStr = booking.getStartTime().toString();
                }

                String endTimeStr = "";
                if (booking.getEndTime() != null) {
                    endTimeStr = booking.getEndTime().toString();
                }
                result.add(new OrderResponse(booking.getId(), clientId, clientName, clientAvatar, dateStr, booking.isAllDay(), startTimeStr, endTimeStr, statusStr));
            }
        }
        result.sort(Comparator.comparing(OrderResponse::getDate).reversed());
        return result;
    }
}
