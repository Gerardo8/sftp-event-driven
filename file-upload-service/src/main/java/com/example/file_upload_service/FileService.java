package com.example.file_upload_service;

import lombok.RequiredArgsConstructor;
import org.apache.commons.net.ftp.FTPFile;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.integration.file.FileHeaders;
import org.springframework.integration.file.remote.RemoteFileTemplate;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.io.InputStream;
import java.util.UUID;
import java.util.concurrent.Executors;

@Service
@RequiredArgsConstructor
public class FileService {

    private final RemoteFileTemplate<FTPFile> remoteFileTemplate;

    public Flux<FileUploadResponse> save(Flux<FilePart> filePartFlux) {

        return filePartFlux
                .flatMap(fileParts -> DataBufferUtils.join(fileParts.content())
                        .map(DataBuffer::asInputStream)
                        .flatMap(this::send))
                .map(FileUploadResponse::new);
    }

    private Mono<String> send(InputStream inputStream) {

        return Mono.fromCallable(() -> this.remoteFileTemplate.send(
                MessageBuilder.withPayload(inputStream)
                        .setHeader(FileHeaders.FILENAME, UUID.randomUUID() + ".txt")
                        .build())
        );
    }

}
