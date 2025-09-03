package com.example.sftp_server.producer;

import com.example.sftp_server.model.FileEvent;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.core.GenericSelector;
import org.springframework.integration.core.GenericTransformer;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.dsl.MessageChannels;
import org.springframework.integration.event.inbound.ApplicationEventListeningMessageProducer;
import org.springframework.integration.ftp.server.ApacheMinaFtpEvent;
import org.springframework.integration.ftp.server.FileWrittenEvent;
import org.springframework.integration.kafka.dsl.Kafka;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.MessageChannel;

import java.util.Map;

import static com.example.sftp_server.producer.KafkaConfiguration.KAFKA_OUT_TOPIC;

//@Configuration
public class IntegrationConfiguration {

    @Bean
    public MessageChannel kafkaMessageChannel() {
        return MessageChannels.direct().getObject();
    }

    @Bean
    public ApplicationEventListeningMessageProducer applicationEventListeningMessageProducer() {
        var producer = new ApplicationEventListeningMessageProducer();
        producer.setEventTypes(ApacheMinaFtpEvent.class);
        producer.setOutputChannel(this.kafkaMessageChannel());
        return producer;
    }

    @Bean
    public IntegrationFlow outboundKafkaFlow(KafkaTemplate<Object, Object> fileEventKafkaTemplate) {

        final var kafkaOutboundAdapter = Kafka.outboundChannelAdapter(fileEventKafkaTemplate);

        return IntegrationFlow.from(this.kafkaMessageChannel())
                .filter((GenericSelector<ApacheMinaFtpEvent>) source -> source instanceof FileWrittenEvent)
                .transform((GenericTransformer<ApacheMinaFtpEvent, String>) source -> ((FileWrittenEvent) source).getRequest().getArgument())
                .transform(FileEvent::new)
                .enrichHeaders(Map.of(KafkaHeaders.TOPIC, KAFKA_OUT_TOPIC))
                .handle(kafkaOutboundAdapter)
                .get();
    }
}
