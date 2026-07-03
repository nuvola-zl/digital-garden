package com.garden.entity.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AiSuggestRequest {

    @NotBlank
    private String content;

    private int suggestCount = 5;
}
