package com.example.sftp_server.repository;

import lombok.Builder;
import org.springframework.data.annotation.Id;

import java.util.List;

@Builder
public record UserEntity(
        @Id
        String username,
        String password,
        Boolean enabled,
        List<String> authorities
) {
}
