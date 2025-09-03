package com.example.graphql_service.consumer;

import com.example.graphql_service.model.Message;
import lombok.RequiredArgsConstructor;
import org.apache.pulsar.client.api.Schema;
import org.apache.pulsar.reactive.client.api.EndOfStreamAction;
import org.apache.pulsar.reactive.client.api.ReactivePulsarClient;
import org.apache.pulsar.reactive.client.api.StartAtSpec;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

@Component
@RequiredArgsConstructor
public class ReactiveMessageTopicReader {

    private static final String PULSAR_IN_TOPIC = "messages-topic";

    private final ReactivePulsarClient reactivePulsarClient;

    public Flux<Message> messageFlux() {

        return this.reactivePulsarClient.messageReader(Schema.STRING)
                .topic(PULSAR_IN_TOPIC)
                .subscriptionName(PULSAR_IN_TOPIC.concat("-subscription"))
                .startAtSpec(StartAtSpec.ofEarliest())
                .endOfStreamAction(EndOfStreamAction.POLL)
                .build()
                .readMany()
                .map(stringMessage -> new Message(stringMessage.getKey(), stringMessage.getValue()));


    }
}
