package com.example.ubernotificationservice.repositories;

import com.example.ubernotificationservice.models.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    boolean existsByBookingId(Long bookingId);

    List<Notification> findByPassengerIdOrderByIdDesc(Long passengerId);
}
