package com.skillbiosis.service;

import com.skillbiosis.model.Category;
import com.skillbiosis.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public List<Category> getAllCategoriesSorted() {
        return categoryRepository.findAllSorted();
    }
}
