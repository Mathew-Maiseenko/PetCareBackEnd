package com.example.petcare.order;

import com.example.petcare.order.dto.OrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    public List<OrderResponse> getOrders(Authentication authentication, @RequestParam(required = false) String status) {
        UUID masterId = (UUID) authentication.getPrincipal();
        return orderService.getMasterOrders(masterId, status);
    }
}