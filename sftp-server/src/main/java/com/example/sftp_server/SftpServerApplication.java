package com.example.sftp_server;

import com.example.sftp_server.repository.UserEntity;
import com.example.sftp_server.repository.UserEntityRepository;
import com.example.sftp_server.security.FtpUser;
import org.apache.ftpserver.ftplet.FtpException;
import org.apache.ftpserver.ftplet.UserManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.File;
import java.util.List;
import java.util.stream.Stream;

@SpringBootApplication
public class SftpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(SftpServerApplication.class, args);
    }

    public ApplicationRunner runner(@Value("${ftp.root:${HOME}/Desktop/root}") File root, UserManager userManager, UserEntityRepository userEntityRepository) {

        return args -> {

            userEntityRepository.deleteAll();

            final Stream<FtpUser> ftpUserStream = Stream.of("gerardo", "zidane", "nina", "enzo")
                    .map(s -> UserEntity.builder()
                            .username(s)
                            .password("pw")
                            .authorities(List.of("WRITE", "CONCURRENT_LOGIN", "TRANSFER_RATE"))
                            .enabled(true)
                            .build())
                    .map(userEntity -> new FtpUser(userEntity, root));

            ftpUserStream
                    .forEach(ftpUser -> {
                        try {
                            userManager.save(ftpUser);
                        } catch (FtpException e) {
                            throw new RuntimeException(e);
                        }
                    });
        };
    }

}
