package com.example.ubernotificationservice.events;

import java.time.Instant;

// Same fields as the event in the booking service. The two services share only the JSON, not the class.
public record RideBookedEvent(Long bookingId, Long passengerId, Instant bookedAt) {
}
