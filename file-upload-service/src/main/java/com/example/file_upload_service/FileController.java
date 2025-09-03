package com.example.file_upload_service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/file")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @PostMapping("/upload-files")
    public Flux<FileUploadResponse> uploadFileWithoutEntity(@RequestPart("files") Flux<FilePart> filePartFlux) {

        return this.fileService.save(filePartFlux);
    }
}
