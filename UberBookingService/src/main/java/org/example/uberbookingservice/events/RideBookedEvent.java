package org.example.uberbookingservice.events;

import java.time.Instant;

// The message that is sent to Kafka (as JSON) when a passenger books a ride
public record RideBookedEvent(Long bookingId, Long passengerId, Instant bookedAt) {
}
