package com.skillbiosis.controller;

import com.skillbiosis.model.Category;
import com.skillbiosis.model.User;
import com.skillbiosis.service.AdminService;
import com.skillbiosis.service.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final CurrentUserService currentUserService;

    /* ==========================================================
                    GET CURRENT ADMIN
       ========================================================== */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentAdmin() {
        User u = currentUserService.getRequiredCurrentUser();
        return ResponseEntity.ok(
                Map.of(
                        "id", u.getId(),
                        "email", u.getEmail(),
                        "role", u.getRole(),
                        "active", u.getActive()
                )
        );
    }

    /* ==========================================================
                        USERS
       ========================================================== */

    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsers());
    }

    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateUser(
            @PathVariable Long id,
            @RequestBody Map<String, String> body
    ) {
        String role = body.get("role");
        boolean active = Boolean.parseBoolean(body.get("active"));

        adminService.updateUser(id, role, active);

        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        adminService.deleteUser(id);
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    /* ==========================================================
                        CATEGORIES
       ========================================================== */

    @GetMapping("/categories")
    public ResponseEntity<?> getCategories() {
        return ResponseEntity.ok(adminService.getAllCategories());
    }

    @PostMapping("/categories")
    public ResponseEntity<?> createCategory(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        String color = body.get("color");

        Category c = adminService.createCategory(name, color);

        return ResponseEntity.ok(Map.of(
                "id", c.getId(),
                "name", c.getName(),
                "color", c.getColor()
        ));
    }

    @PutMapping("/categories/{id}")
    public ResponseEntity<?> updateCategory(
            @PathVariable Long id,
            @RequestBody Map<String, String> body
    ) {
        String name = body.get("name");
        String color = body.get("color");

        adminService.updateCategory(id, name, color);

        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    @DeleteMapping("/categories/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) {
        adminService.deleteCategory(id);
        return ResponseEntity.ok(Map.of("status", "ok"));
    }
}
