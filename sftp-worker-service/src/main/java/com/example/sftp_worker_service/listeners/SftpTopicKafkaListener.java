package com.example.sftp_worker_service.listeners;

import com.example.sftp_worker_service.model.FileEvent;
import lombok.RequiredArgsConstructor;
import org.apache.commons.net.ftp.FTPFile;
import org.springframework.integration.file.remote.RemoteFileTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.kafka.support.SendResult;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.UUID;
import java.util.concurrent.ExecutionException;

import static com.example.sftp_worker_service.config.KafkaConfiguration.KAFKA_IN_TOPIC;
import static com.example.sftp_worker_service.config.KafkaConfiguration.KAFKA_OUT_TOPIC;

//@Component
@RequiredArgsConstructor
public class SftpTopicKafkaListener {

    private final RemoteFileTemplate<FTPFile> remoteFileTemplate;
    private final KafkaTemplate<Object, Object> kafkaTemplate;

    @KafkaListener(groupId = "sftp-consumer-group", topics = KAFKA_IN_TOPIC)
    public void kafkaListener(@Header(KafkaHeaders.OFFSET) int offset, //
                              @Header(KafkaHeaders.RECEIVED_PARTITION) int partition, //
                              @Payload FileEvent fileEvent) {

        System.out.println("@KafkaListener(" + offset + "," + partition + "): " + fileEvent);

        this.remoteFileTemplate.get(fileEvent.fileName(), stream -> {

            final BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(stream));

            bufferedReader.lines()
                    .peek(System.out::println)
                    .map(this::send)
                    .forEach(System.out::println);
        });

    }


    private SendResult<Object, Object> send(final String line) {

        try {
            return this.kafkaTemplate.send(KAFKA_OUT_TOPIC, UUID.randomUUID().toString(), line).get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        }
    }
}
