package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AudioFileResponse {
    private String audioId;
    private String audioUrl;
    private String uploadedBy;
    private String createdAt;
}
