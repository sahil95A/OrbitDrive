package org.example.uberbookingservice.configuration;


import java.util.HashMap;
import java.util.Map;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

@Configuration
@EnableKafka

public class KafkaConfig {

    public static final String RIDE_BOOKED_TOPIC = "ride-booked";

    @Bean
    public NewTopic sampleTopic() {
        return new NewTopic("sample-topic", 1, (short)1);
    }

    // 3 partitions, so up to 3 consumers in one group can share the work
    @Bean
    public NewTopic rideBookedTopic() {
        return new NewTopic(RIDE_BOOKED_TOPIC, 3, (short)1);
    }

    @Bean
    public ProducerFactory<String, String> producerFactory() { // tells how kafkatemp is created
        Map<String, Object> configProps = new HashMap<>();
        configProps.put(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                "uber-kafka:9092");
        configProps.put(
                ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,   //serializeing the data
                StringSerializer.class);
        configProps.put(
                ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class);
        // If Kafka is down, send() waits for it. The default is 60 seconds, too long for a booking request.
        configProps.put(
                ProducerConfig.MAX_BLOCK_MS_CONFIG,
                2000);
        return new DefaultKafkaProducerFactory<>(configProps);
    }

    @Bean
    public KafkaTemplate<String, String> kafkaTemplate() {
        return new KafkaTemplate<>(producerFactory());
    }



    @Bean
    public ConsumerFactory<String, String> consumerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                "uber-kafka:9092");
        props.put(
                ConsumerConfig.GROUP_ID_CONFIG,
                "sample-group-2  ");
        props.put(
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, //consumer deserialize the data
                StringDeserializer.class);
        props.put(
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class);
        return new DefaultKafkaConsumerFactory<>(props);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, String>
    kafkaListenerContainerFactory() {

        ConcurrentKafkaListenerContainerFactory<String, String> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory());
        return factory;
    }

}
