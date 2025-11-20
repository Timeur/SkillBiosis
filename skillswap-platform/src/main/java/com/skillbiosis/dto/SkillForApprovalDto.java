package com.skillbiosis.dto;

import com.skillbiosis.model.SkillStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class SkillForApprovalDto {

    private Long id;

    private String title;
    private String shortDescription;
    private String fullDescription;

    private String imageUrl;
    private String fileUrl;

    private List<AttachedFileDto> attachedFiles;

    private Long categoryId;
    private String categoryName;

    private Long ownerId;
    private String ownerEmail;
    private String ownerName;

    private SkillStatus status;   // <-- ДОБАВЛЕНО

    private LocalDateTime createdAt;
}
