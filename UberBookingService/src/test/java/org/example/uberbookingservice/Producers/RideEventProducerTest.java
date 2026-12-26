package org.example.uberbookingservice.Producers;

import org.apache.kafka.common.KafkaException;
import org.example.uberbookingservice.events.RideBookedEvent;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.core.KafkaTemplate;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SuppressWarnings("unchecked")
class RideEventProducerTest {

    private final KafkaTemplate<String, String> kafkaTemplate = mock(KafkaTemplate.class);
    private final ObjectMapper objectMapper = JsonMapper.builder().build();
    private final RideEventProducer producer = new RideEventProducer(kafkaTemplate, objectMapper);
    private final RideBookedEvent event = new RideBookedEvent(7L, 3L, Instant.parse("2026-12-26T10:00:00Z"));

    @Test
    void sendsTheEventAsJsonWithTheBookingIdAsKey() {
        when(kafkaTemplate.send(anyString(), anyString(), anyString())).thenReturn(new CompletableFuture<>());

        producer.sendRideBooked(event);

        ArgumentCaptor<String> message = ArgumentCaptor.forClass(String.class);
        verify(kafkaTemplate).send(eq("ride-booked"), eq("7"), message.capture());
        JsonNode json = objectMapper.readTree(message.getValue());
        assertEquals(7, json.get("bookingId").asLong());
        assertEquals(3, json.get("passengerId").asLong());
        assertEquals("2026-12-26T10:00:00Z", json.get("bookedAt").asString());
    }

    @Test
    void doesNotFailTheBookingWhenKafkaIsDown() {
        when(kafkaTemplate.send(anyString(), anyString(), anyString())).thenThrow(new KafkaException("Kafka is down"));

        assertDoesNotThrow(() -> producer.sendRideBooked(event));
    }
}
