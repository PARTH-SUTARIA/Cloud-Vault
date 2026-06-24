package com.example.cloudvault.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FolderDTO {

    private String name;
    private String path;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

