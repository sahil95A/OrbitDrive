package com.example.ubernotificationservice.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Unique, so the same event can never create two notifications
    @Column(nullable = false, unique = true)
    private Long bookingId;

    @Column(nullable = false)
    private Long passengerId;

    @Column(nullable = false)
    private String message;

    @Column(nullable = false)
    private Instant createdAt;
}
