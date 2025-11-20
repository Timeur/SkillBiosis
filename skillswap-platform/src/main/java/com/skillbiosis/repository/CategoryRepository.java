package com.skillbiosis.repository;

import com.skillbiosis.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    // НУЖНО. Исправляет ошибки в AdminService
    Optional<Category> findByName(String name);

    // Категория Other всегда последняя
    @Query("""
           SELECT c FROM Category c
           ORDER BY
               CASE WHEN LOWER(c.name) = 'other' THEN 1 ELSE 0 END,
               c.id
           """)
    List<Category> findAllSorted();
}
