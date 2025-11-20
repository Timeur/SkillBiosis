package com.skillbiosis.controller;

import com.skillbiosis.service.CategoryService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class CategoryControllerTest {

    @Test
    void getAllCategories_returnsList() {
        CategoryService service = mock(CategoryService.class);
        CategoryController controller = new CategoryController(service);

        when(service.getAllCategoriesSorted()).thenReturn(List.of());

        var result = controller.getAllCategories().getBody();

        assertTrue(result instanceof List);
    }
}
