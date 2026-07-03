package com.garden.entity.dto;

import lombok.Data;

@Data
public class NoteUpdateRequest {

    private String title;
    private String content;
}
