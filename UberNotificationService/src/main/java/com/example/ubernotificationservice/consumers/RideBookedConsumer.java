package com.example.ubernotificationservice.consumers;

import com.example.ubernotificationservice.configuration.KafkaConfig;
import com.example.ubernotificationservice.events.RideBookedEvent;
import com.example.ubernotificationservice.models.Notification;
import com.example.ubernotificationservice.repositories.NotificationRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class RideBookedConsumer {

    private static final Logger log = LoggerFactory.getLogger(RideBookedConsumer.class);

    private final NotificationRepository notificationRepository;
    private final ObjectMapper objectMapper;

    public RideBookedConsumer(NotificationRepository notificationRepository, ObjectMapper objectMapper) {
        this.notificationRepository = notificationRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = KafkaConfig.RIDE_BOOKED_TOPIC)
    public void onRideBooked(String message) throws JsonProcessingException {
        RideBookedEvent event = objectMapper.readValue(message, RideBookedEvent.class);

        // Kafka can deliver the same event twice, for example if this service stops before it saves its offset
        if (notificationRepository.existsByBookingId(event.bookingId())) {
            log.info("Booking {} already has a notification, skipping", event.bookingId());
            return;
        }

        notificationRepository.save(Notification.builder()
                .bookingId(event.bookingId())
                .passengerId(event.passengerId())
                .message("Your ride " + event.bookingId() + " is booked. We are finding a driver.")
                .createdAt(event.bookedAt())
                .build());
    }
}
