package com.skillbiosis.controller;

import com.skillbiosis.service.SkillService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/manager/skills")
public class ManagerController {

    private final SkillService skillService;

    /**
     * Новый универсальный endpoint — возвращает ВСЕ навыки:
     * WAITING → APPROVED → REJECTED
     */
    @GetMapping("/all")
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(skillService.getSkillsForManager());
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<?> approve(@PathVariable Long id) {
        skillService.approveSkill(id);
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<?> reject(@PathVariable Long id, @RequestBody Map<String, String> body) {
        skillService.rejectSkill(id);
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    @PostMapping("/delete-rejected")
    public ResponseEntity<?> deleteRejected() {
        skillService.deleteRejected();
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
