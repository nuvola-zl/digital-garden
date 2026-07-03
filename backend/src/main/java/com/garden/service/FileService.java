package com.garden.service;

import com.garden.entity.dto.FileUploadResponse;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

public interface FileService {

    FileUploadResponse upload(MultipartFile file, UUID noteId);

    void preview(UUID id, HttpServletResponse response) throws IOException;

    void download(UUID id, HttpServletResponse response) throws IOException;

    void delete(UUID id);
}
