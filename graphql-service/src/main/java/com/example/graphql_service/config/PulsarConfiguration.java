package com.example.graphql_service.config;

import org.apache.pulsar.client.api.Schema;
import org.apache.pulsar.reactive.client.api.ReactivePulsarClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.pulsar.core.DefaultSchemaResolver;
import org.springframework.pulsar.core.SchemaResolver;

@Configuration
public class PulsarConfiguration {

    @Bean
    public SchemaResolver.SchemaResolverCustomizer<DefaultSchemaResolver> schemaResolverCustomizer() {
        return (schemaResolver) -> {
            schemaResolver.addCustomSchemaMapping(String.class, Schema.STRING);
        };
    }

}
