package com.skillbiosis.service;

import com.skillbiosis.dto.AttachedFileDto;
import com.skillbiosis.dto.SkillForApprovalDto;
import com.skillbiosis.model.*;
import com.skillbiosis.repository.CategoryRepository;
import com.skillbiosis.repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SkillService {

    private final SkillRepository skillRepository;
    private final CategoryRepository categoryRepository;
    private final CurrentUserService currentUserService;

    /* ================================
     * GET APPROVED
     * ================================ */
    public List<SkillForApprovalDto> getApprovedSkills() {
        return skillRepository.findByStatus(SkillStatus.APPROVED)
                .stream()
                .map(this::toApprovalDto)
                .collect(Collectors.toList());
    }

    public SkillForApprovalDto getSkillById(Long id) {
        Skill s = skillRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Skill not found"));
        return toApprovalDto(s);
    }

    /* ================================
     * CREATE SKILL
     * ================================ */
    public Skill createSkill(
            String title,
            String shortDescription,
            String fullDescription,
            Long categoryId,
            MultipartFile imageFile,
            MultipartFile materialFile,
            String generatedImageBase64
    ) throws IOException {

        User owner = currentUserService.getRequiredCurrentUser();

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        Skill skill = new Skill();
        skill.setTitle(title);
        skill.setShortDescription(shortDescription);
        skill.setFullDescription(fullDescription);
        skill.setCategory(category);
        skill.setOwner(owner);
        skill.setStatus(SkillStatus.WAITING);
        skill.setCreatedAt(LocalDateTime.now());

        if (generatedImageBase64 != null && !generatedImageBase64.isBlank()) {
            skill.setImageUrl(saveBase64Image(generatedImageBase64));
        } else if (imageFile != null && !imageFile.isEmpty()) {
            skill.setImageUrl(saveFile(imageFile));
        }

        if (materialFile != null && !materialFile.isEmpty()) {
            skill.setFileUrl(saveFile(materialFile));
        }

        return skillRepository.save(skill);
    }


    /* ================================
     * SAVE FILE HELPERS
     * ================================ */
    private String saveFile(MultipartFile file) throws IOException {
        String uploadDir = "uploads/skills/";
        Files.createDirectories(Path.of(uploadDir));

        String name = System.currentTimeMillis() + "_" + sanitizeFilename(file.getOriginalFilename());
        Path path = Path.of(uploadDir + name);

        Files.copy(file.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);
        return "/" + uploadDir + name;
    }

    private String sanitizeFilename(String name) {
        if (name == null) return "file";
        return name.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    private String saveBase64Image(String base64) throws IOException {
        String uploadDir = "uploads/skills/";
        Files.createDirectories(Path.of(uploadDir));

        String clean = base64.contains(",") ? base64.substring(base64.indexOf(",") + 1) : base64;
        byte[] bytes = Base64.getDecoder().decode(clean);

        String fileName = "gen_" + System.currentTimeMillis() + ".jpg";
        Path path = Path.of(uploadDir + fileName);

        Files.write(path, bytes);
        return "/" + uploadDir + fileName;
    }


    /* ================================
     * DELETE FILE (SAFE)
     * ================================ */
    private void deleteFileIfExists(String fileUrl) {
        try {
            if (fileUrl == null || fileUrl.isBlank()) return;

            String cleanPath = fileUrl.replaceFirst("^/", "");

            if (!cleanPath.startsWith("uploads/skills/")) {
                System.out.println("SECURITY WARNING: Not inside uploads/skills → " + cleanPath);
                return;
            }

            Path path = Path.of(cleanPath);

            if (Files.exists(path) && Files.isRegularFile(path)) {
                Files.delete(path);
                System.out.println("Deleted file: " + cleanPath);
            }

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("FAILED to delete file: " + fileUrl);
        }
    }


    /* ================================
     * DELETE SINGLE SKILL
     * ================================ */
    public void deleteSkill(Long id) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Skill not found"));

        deleteFileIfExists(skill.getImageUrl());
        deleteFileIfExists(skill.getFileUrl());

        skillRepository.delete(skill);

        System.out.println("Deleted skill (and files) with id: " + id);
    }


    /* ================================
     * MANAGER API
     * ================================ */
    public List<SkillForApprovalDto> getSkillsForManager() {
        List<Skill> list = skillRepository.findAll();

        Comparator<Skill> byStatus = Comparator.comparingInt(s -> switch (s.getStatus()) {
            case WAITING -> 0;
            case APPROVED -> 1;
            case REJECTED -> 2;
        });

        return list.stream()
                .sorted(byStatus.thenComparing(
                        Skill::getCreatedAt,
                        Comparator.nullsLast(Comparator.reverseOrder())
                ))
                .map(this::toApprovalDto)
                .collect(Collectors.toList());
    }

    public void approveSkill(Long id) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Skill not found"));

        skill.setStatus(SkillStatus.APPROVED);
        skillRepository.save(skill);
    }

    public void rejectSkill(Long id) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Skill not found"));

        skill.setStatus(SkillStatus.REJECTED);

        skillRepository.save(skill);
    }

    public void deleteRejected() {
        List<Skill> rejected = skillRepository.findByStatus(SkillStatus.REJECTED);

        for (Skill s : rejected) {
            deleteFileIfExists(s.getImageUrl());
            deleteFileIfExists(s.getFileUrl());
        }

        skillRepository.deleteAll(rejected);

        System.out.println("Deleted ALL rejected skills + files");
    }


    /* ================================
     * DTO
     * ================================ */
    private SkillForApprovalDto toApprovalDto(Skill s) {
        List<AttachedFileDto> files = new ArrayList<>();
        if (s.getFileUrl() != null && !s.getFileUrl().isBlank()) {
            String fileUrl = s.getFileUrl();
            String fileName = fileUrl.substring(fileUrl.lastIndexOf('/') + 1);
            files.add(new AttachedFileDto(fileName, fileUrl));
        }

        SkillForApprovalDto dto = new SkillForApprovalDto();

        dto.setId(s.getId());
        dto.setTitle(s.getTitle());
        dto.setShortDescription(s.getShortDescription());
        dto.setFullDescription(s.getFullDescription());
        dto.setImageUrl(s.getImageUrl());
        dto.setFileUrl(s.getFileUrl());
        dto.setAttachedFiles(files);

        dto.setCategoryId(s.getCategory() != null ? s.getCategory().getId() : null);
        dto.setCategoryName(s.getCategory() != null ? s.getCategory().getName() : null);

        dto.setOwnerId(s.getOwner() != null ? s.getOwner().getId() : null);
        dto.setOwnerEmail(s.getOwner() != null ? s.getOwner().getEmail() : null);

        if (s.getOwner() != null) {
            dto.setOwnerName(
                    (Optional.ofNullable(s.getOwner().getFirst_name()).orElse("") + " " +
                     Optional.ofNullable(s.getOwner().getLast_name()).orElse(""))
                    .trim()
            );
        }

        dto.setStatus(s.getStatus());
        dto.setCreatedAt(s.getCreatedAt());

        return dto;
    }
}
