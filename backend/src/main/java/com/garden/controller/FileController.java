package com.garden.controller;

import com.garden.entity.dto.FileUploadResponse;
import com.garden.entity.dto.Result;
import com.garden.service.FileService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<FileUploadResponse> upload(@RequestParam("file") MultipartFile file,
                                               @RequestParam(required = false) UUID noteId) {
        return Result.success(fileService.upload(file, noteId));
    }

    @GetMapping("/{id}/preview")
    public void preview(@PathVariable UUID id, HttpServletResponse response) throws IOException {
        fileService.preview(id, response);
    }

    @GetMapping("/{id}/download")
    public void download(@PathVariable UUID id, HttpServletResponse response) throws IOException {
        fileService.download(id, response);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable UUID id) {
        fileService.delete(id);
        return Result.success();
    }
}
