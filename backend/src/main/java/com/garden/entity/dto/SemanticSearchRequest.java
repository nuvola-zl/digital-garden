package com.garden.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SemanticSearchRequest {

    @NotBlank(message = "查询内容不能为空")
    private String query;

    private int limit = 10;
}
