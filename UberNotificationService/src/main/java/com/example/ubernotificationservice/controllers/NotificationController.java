package com.example.ubernotificationservice.controllers;

import com.example.ubernotificationservice.dtos.NotificationDto;
import com.example.ubernotificationservice.repositories.NotificationRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationRepository notificationRepository;

    public NotificationController(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @GetMapping("/passenger/{passengerId}")
    public List<NotificationDto> getPassengerNotifications(@PathVariable Long passengerId) {
        return notificationRepository.findByPassengerIdOrderByIdDesc(passengerId).stream()
                .map(n -> new NotificationDto(n.getId(), n.getBookingId(), n.getMessage(), n.getCreatedAt()))
                .toList();
    }
}
