package com.skillbiosis.service;

import com.skillbiosis.model.Category;
import com.skillbiosis.repository.CategoryRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class CategoryServiceTest {

    @Test
    void getAllCategoriesSorted_placesOtherLast() {
        CategoryRepository repo = mock(CategoryRepository.class);
        CategoryService service = new CategoryService(repo);

        Category a = new Category();
        a.setId(1L);
        a.setName("IT");

        Category b = new Category();
        b.setId(2L);
        b.setName("Mathematics");

        Category other = new Category();
        other.setId(3L);
        other.setName("Other");

        when(repo.findAllSorted()).thenReturn(List.of(a, b, other));

        List<Category> result = service.getAllCategoriesSorted();

        assertEquals("Other", result.get(result.size() - 1).getName());
    }
}
