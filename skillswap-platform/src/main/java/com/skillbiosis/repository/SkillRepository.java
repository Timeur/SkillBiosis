package com.skillbiosis.repository;

import com.skillbiosis.model.Skill;
import com.skillbiosis.model.SkillStatus;
import com.skillbiosis.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SkillRepository extends JpaRepository<Skill, Long> {
    List<Skill> findByStatus(SkillStatus status);
    List<Skill> findByCategory(Category category);
    List<Skill> findByCategoryId(Long categoryId);
    List<Skill> findByOwnerId(Long ownerId);
}
