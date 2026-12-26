package com.example.ubernotificationservice.consumers;

import com.example.ubernotificationservice.models.Notification;
import com.example.ubernotificationservice.repositories.NotificationRepository;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RideBookedConsumerTest {

    private static final String EVENT = "{\"bookingId\":7,\"passengerId\":3,\"bookedAt\":\"2026-12-26T10:00:00Z\"}";

    private final NotificationRepository repository = mock(NotificationRepository.class);
    private final RideBookedConsumer consumer = new RideBookedConsumer(repository,
            JsonMapper.builder().addModule(new JavaTimeModule()).build());

    @Test
    void savesANotificationForThePassenger() throws Exception {
        consumer.onRideBooked(EVENT);

        ArgumentCaptor<Notification> saved = ArgumentCaptor.forClass(Notification.class);
        verify(repository).save(saved.capture());
        assertEquals(7L, saved.getValue().getBookingId());
        assertEquals(3L, saved.getValue().getPassengerId());
    }

    @Test
    void skipsAnEventItHasAlreadySaved() throws Exception {
        when(repository.existsByBookingId(7L)).thenReturn(true);

        consumer.onRideBooked(EVENT);

        verify(repository, never()).save(any());
    }
}
