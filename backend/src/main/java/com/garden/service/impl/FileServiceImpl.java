package com.garden.service.impl;

import com.garden.config.GardenProperties;
import com.garden.entity.dto.FileUploadResponse;
import com.garden.entity.relational.Attachment;
import com.garden.exception.BusinessException;
import com.garden.repository.relational.AttachmentRepository;
import com.garden.security.SecurityUtil;
import com.garden.service.FileService;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FileServiceImpl implements FileService {

    private final MinioClient minioClient;
    private final GardenProperties properties;
    private final AttachmentRepository attachmentRepository;

    @Override
    @Transactional
    public FileUploadResponse upload(MultipartFile file, UUID noteId) {
        UUID userId = SecurityUtil.getCurrentUserId();
        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "file";
        String ext = originalName.contains(".") ? originalName.substring(originalName.lastIndexOf('.')) : "";
        String objectKey = String.format("attachments/%s/%s/%s%s",
                userId,
                LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM")),
                UUID.randomUUID(),
                ext);
        String bucket = properties.getMinio().getBucketName();

        try (InputStream stream = file.getInputStream()) {
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectKey)
                    .stream(stream, file.getSize(), -1)
                    .contentType(file.getContentType())
                    .build());
        } catch (Exception e) {
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }

        Attachment att = new Attachment();
        att.setFileName(originalName);
        att.setFileKey(objectKey);
        att.setFileSize(file.getSize());
        att.setMimeType(file.getContentType() != null ? file.getContentType() : "application/octet-stream");
        att.setNoteId(noteId);
        att.setUploaderId(userId);
        attachmentRepository.save(att);

        String url = properties.getMinio().getEndpoint() + "/" + bucket + "/" + objectKey;
        return new FileUploadResponse(att.getId().toString(), originalName, url, file.getSize());
    }

    @Override
    public void preview(UUID id, HttpServletResponse response) throws IOException {
        streamFile(id, response, false);
    }

    @Override
    public void download(UUID id, HttpServletResponse response) throws IOException {
        streamFile(id, response, true);
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        Attachment att = attachmentRepository.findById(id).orElseThrow(() -> new BusinessException("文件不存在"));
        if (!att.getUploaderId().equals(SecurityUtil.getCurrentUserId())) {
            throw new BusinessException(403, "无权删除");
        }
        try {
            minioClient.removeObject(RemoveObjectArgs.builder()
                    .bucket(properties.getMinio().getBucketName())
                    .object(att.getFileKey())
                    .build());
        } catch (Exception e) {
            throw new BusinessException("文件删除失败");
        }
        attachmentRepository.delete(att);
    }

    private void streamFile(UUID id, HttpServletResponse response, boolean asDownload) throws IOException {
        Attachment att = attachmentRepository.findById(id).orElseThrow(() -> new BusinessException("文件不存在"));
        response.setContentType(att.getMimeType());
        if (asDownload) {
            response.setHeader("Content-Disposition", "attachment; filename=\"" + att.getFileName() + "\"");
        }
        try (InputStream stream = minioClient.getObject(GetObjectArgs.builder()
                .bucket(properties.getMinio().getBucketName())
                .object(att.getFileKey())
                .build())) {
            stream.transferTo(response.getOutputStream());
        } catch (Exception e) {
            throw new BusinessException("文件读取失败");
        }
    }
}
