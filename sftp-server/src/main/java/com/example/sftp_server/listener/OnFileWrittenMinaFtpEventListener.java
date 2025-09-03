package com.example.sftp_server.listener;

import com.example.sftp_server.model.FileEvent;
import lombok.RequiredArgsConstructor;
import org.apache.pulsar.reactive.client.api.ReactivePulsarClient;
import org.springframework.context.ApplicationListener;
import org.springframework.integration.ftp.server.FileWrittenEvent;
import org.springframework.pulsar.reactive.core.ReactivePulsarTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OnFileWrittenMinaFtpEventListener implements ApplicationListener<FileWrittenEvent> {

    private static final String PULSAR_OUT_TOPIC = "sftp-topic";

    private final ReactivePulsarTemplate<FileEvent> reactivePulsarTemplate;
    private final ReactivePulsarClient reactivePulsarClient;

    @Override
    public void onApplicationEvent(FileWrittenEvent event) {

        final String argument = event.getRequest().getArgument();

        this.reactivePulsarTemplate.newMessage(new FileEvent(argument))
                .withMessageCustomizer(messageSpecBuilder -> {
                    messageSpecBuilder.key(UUID.randomUUID().toString());
                })
                .withTopic(PULSAR_OUT_TOPIC)
                .send()
                .subscribe();
    }
}
