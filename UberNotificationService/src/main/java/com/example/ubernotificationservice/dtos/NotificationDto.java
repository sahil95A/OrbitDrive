package com.example.ubernotificationservice.dtos;

import java.time.Instant;

public record NotificationDto(Long id, Long bookingId, String message, Instant createdAt) {
}
