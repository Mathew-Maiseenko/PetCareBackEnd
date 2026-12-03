package com.example.petcare.repository;

import com.example.petcare.entity.Notification;
import java.util.UUID;

import com.example.petcare.entity.enums.NotificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    long countByUserIdAndIsReadFalse(UUID userId);

    Page<Notification> findByUserIdAndStatus(UUID userId, NotificationStatus status, Pageable pageable);

    Page<Notification> findByUserId(UUID userId, Pageable pageable);
}
