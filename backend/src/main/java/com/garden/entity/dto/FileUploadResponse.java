package com.garden.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FileUploadResponse {

    private String fileId;
    private String fileName;
    private String url;
    private Long size;
}
