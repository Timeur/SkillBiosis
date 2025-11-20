package com.skillbiosis.service;

import com.skillbiosis.model.Category;
import com.skillbiosis.model.Skill;
import com.skillbiosis.model.User;
import com.skillbiosis.model.Role;
import com.skillbiosis.repository.CategoryRepository;
import com.skillbiosis.repository.SkillRepository;
import com.skillbiosis.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AdminService {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final SkillRepository skillRepository;
    private final CurrentUserService currentUserService;

    /* ==========================================================
                        USERS
       ========================================================== */

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public void updateUser(Long userId, String roleStr, boolean active) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        User current = currentUserService.getRequiredCurrentUser();

        // нельзя изменить самого себя
        if (current.getId().equals(userId)) {
            throw new RuntimeException("You cannot modify yourself");
        }

        Role newRole = Role.valueOf(roleStr);

        user.setRole(newRole);
        user.setActive(active);

        userRepository.save(user);
    }

    public void deleteUser(Long userId) {
        User current = currentUserService.getRequiredCurrentUser();

        if (current.getId().equals(userId)) {
            throw new RuntimeException("You cannot delete yourself");
        }

        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found");
        }

        // Удаляем навыки пользователя
        List<Skill> skills = skillRepository.findByOwnerId(userId);
        for (Skill s : skills) {
            skillRepository.delete(s);
        }

        userRepository.deleteById(userId);
    }

    /* ==========================================================
                        CATEGORIES
       ========================================================== */

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Category createCategory(String name, String color) {
        if (categoryRepository.findByName(name).isPresent()) {
            throw new RuntimeException("Category already exists");
        }

        Category c = new Category();
        c.setName(name);
        c.setColor(color);
        c.setCreatedAt(java.time.LocalDateTime.now());

        return categoryRepository.save(c);
    }

    public void updateCategory(Long id, String name, String color) {
        Category c = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        // Категория "Other" не изменяется
        if (c.getName().equalsIgnoreCase("Other")) {
            throw new RuntimeException("Category 'Other' cannot be edited");
        }

        c.setName(name);
        c.setColor(color);

        categoryRepository.save(c);
    }

    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        if (category.getName().equalsIgnoreCase("Other")) {
            throw new RuntimeException("Category 'Other' cannot be deleted");
        }

        // Находим или создаём категорию Other
        Category other = categoryRepository.findByName("Other")
                .orElseGet(() -> createCategory("Other", "#888888"));

        // Переносим навыки в Other
        List<Skill> affectedSkills = skillRepository.findByCategoryId(id);
        for (Skill s : affectedSkills) {
            s.setCategory(other);
            skillRepository.save(s);
        }

        // Теперь удаляем категорию
        categoryRepository.delete(category);
    }
}
