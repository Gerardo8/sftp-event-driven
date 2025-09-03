package com.example.graphql_service.consumer;

import com.example.graphql_service.model.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.kafka.receiver.KafkaReceiver;
import reactor.kafka.receiver.ReceiverOptions;

//@Component
@RequiredArgsConstructor
public class MessageTopicConsumer {

    private final ReceiverOptions<String, String> receiverOptions;

    public Flux<Message> receive() {

        return KafkaReceiver.create(this.receiverOptions).receive()
                .map(record -> new Message(record.key(), record.value()))
                .doOnNext(System.out::println);
    }
}
