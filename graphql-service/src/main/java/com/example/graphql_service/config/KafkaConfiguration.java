package com.example.graphql_service.config;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.kafka.receiver.ReceiverOptions;

import java.util.Collections;
import java.util.Map;

@Configuration
public class KafkaConfiguration {

    private static final String BOOTSTRAP_SERVERS = "localhost:9092";
    private static final String KAFKA_IN_TOPIC = "messages-topic";

    @Bean
    public ReceiverOptions<String, String> receiverOptions() {

        final Map<String, Object> props = Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, BOOTSTRAP_SERVERS,
                ConsumerConfig.CLIENT_ID_CONFIG, "message-topic-consumer",
                ConsumerConfig.GROUP_ID_CONFIG, "message-topic-consumer-group",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest"
        );

        return ReceiverOptions.<String, String>create(props)
                .subscription(Collections.singleton(KAFKA_IN_TOPIC));
    }
}
