package com.b2bautomation.catalog.controller;

import com.b2bautomation.catalog.dto.CategoryResponse;
import com.b2bautomation.catalog.dto.CreateCategoryRequest;
import com.b2bautomation.catalog.service.CategoryService;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CategoryControllerTest {

    private final CategoryService categoryService = mock(CategoryService.class);
    private final CategoryController controller = new CategoryController(categoryService);

    @Test
    void createsCategory() {
        CreateCategoryRequest request = new CreateCategoryRequest();
        CategoryResponse response = category(1L, "Software");
        when(categoryService.createCategory(request)).thenReturn(response);

        CategoryResponse result = controller.createCategory(request);

        assertThat(result).isSameAs(response);
        verify(categoryService).createCategory(request);
    }

    @Test
    void getsAllCategories() {
        when(categoryService.getAllCategories()).thenReturn(List.of(category(1L, "Software")));

        List<CategoryResponse> result = controller.getAllCategories();

        assertThat(result).hasSize(1);
        verify(categoryService).getAllCategories();
    }

    private CategoryResponse category(Long id, String name) {
        return new CategoryResponse(id, name, "Description", true, null, null);
    }
}
