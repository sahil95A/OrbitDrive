package org.example.uberbookingservice.Producers;

import org.example.uberbookingservice.configuration.KafkaConfig;
import org.example.uberbookingservice.events.RideBookedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public class RideEventProducer {

    private static final Logger log = LoggerFactory.getLogger(RideEventProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public RideEventProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void sendRideBooked(RideBookedEvent event) {
        // The booking id is the key, so all events of one ride go to the same partition and stay in order
        String key = String.valueOf(event.bookingId());
        try {
            kafkaTemplate.send(KafkaConfig.RIDE_BOOKED_TOPIC, key, objectMapper.writeValueAsString(event))
                    .whenComplete((result, error) -> {
                        if (error != null) {
                            log.error("Could not send ride booked event for booking {}", key, error);
                        }
                    });
        } catch (Exception e) {
            // The booking is already saved. A Kafka problem must not turn it into an error for the passenger.
            log.error("Could not send ride booked event for booking {}", key, e);
        }
    }
}
