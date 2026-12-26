package com.example.ubernotificationservice.configuration;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
public class KafkaConfig {

    public static final String RIDE_BOOKED_TOPIC = "ride-booked";

    // The booking service declares the same topic. Whichever service starts first creates it.
    @Bean
    public NewTopic rideBookedTopic() {
        return new NewTopic(RIDE_BOOKED_TOPIC, 3, (short) 1);
    }

    // If saving fails, try 5 more times, 2 seconds apart. After that the event is logged and skipped.
    // A message that is not valid JSON will never work, so it is skipped at once.
    @Bean
    public DefaultErrorHandler kafkaErrorHandler() {
        DefaultErrorHandler errorHandler = new DefaultErrorHandler(new FixedBackOff(2000L, 5));
        errorHandler.addNotRetryableExceptions(JsonProcessingException.class);
        return errorHandler;
    }
}
