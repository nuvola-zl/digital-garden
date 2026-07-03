package com.garden.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class NoteCreateRequest {

    @NotBlank(message = "标题不能为空")
    private String title;

    private String content;
}
