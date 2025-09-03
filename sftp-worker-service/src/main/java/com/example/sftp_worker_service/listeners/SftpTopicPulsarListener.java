package com.example.sftp_worker_service.listeners;

import com.example.sftp_worker_service.model.FileEvent;
import lombok.RequiredArgsConstructor;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.pulsar.client.api.Message;
import org.apache.pulsar.client.api.MessageId;
import org.apache.pulsar.client.api.Schema;
import org.springframework.integration.file.remote.RemoteFileTemplate;
import org.springframework.pulsar.annotation.PulsarListener;
import org.springframework.pulsar.reactive.core.ReactivePulsarTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SftpTopicPulsarListener {

    private static final String PULSAR_IN_TOPIC = "sftp-topic";
    private static final String PULSAR_OUT_TOPIC = "messages-topic";

    private final RemoteFileTemplate<FTPFile> remoteFileTemplate;
    private final ReactivePulsarTemplate<String> reactivePulsarTemplate;

    @PulsarListener(topics = PULSAR_IN_TOPIC)
    public void fileEventTopicListener(Message<FileEvent> message) {

        System.out.println("Key in: " + message.getKey());
        System.out.println("MessageId in: " + message.getKey());
        this.remoteFileTemplate.get(message.getValue().fileName(), stream -> Flux.fromStream(new BufferedReader(new InputStreamReader(stream)).lines())
                .doOnNext(s -> System.out.println("Line: " + s))
                .flatMap(this::send)
                .doOnNext(messageId -> {
                    System.out.println("MessageId out: " + messageId);
                    System.out.println("Class: " + messageId.getClass());
                })
                .subscribe());
    }

    private Mono<MessageId> send(final String line) {

        return this.reactivePulsarTemplate.newMessage(line)
                .withMessageCustomizer(messageSpecBuilder -> {
                    messageSpecBuilder.key(UUID.randomUUID().toString());
                })
                .withSchema(Schema.STRING)
                .withTopic(PULSAR_OUT_TOPIC)
                .send();
    }

}
