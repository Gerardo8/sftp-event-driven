package com.example.graphql_service.controller;

import com.example.graphql_service.consumer.MessageTopicConsumer;
import com.example.graphql_service.consumer.ReactiveMessageTopicReader;
import com.example.graphql_service.model.Message;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SubscriptionMapping;
import org.springframework.stereotype.Controller;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Controller
@RequiredArgsConstructor
public class MessageGraphqlController {

    //private final MessageTopicConsumer consumer;
    private final ReactiveMessageTopicReader reader;

    @QueryMapping
    public Mono<String> required() {

        return Mono.just("required");
    }

    @SubscriptionMapping
    public Flux<Message> messageSubscription() {

        return this.reader.messageFlux()
                .delayElements(Duration.ofSeconds(1))
                .doOnNext(System.out::println);
    }
}
