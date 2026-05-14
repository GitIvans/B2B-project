package com.b2bautomation.catalog.service;

import com.b2bautomation.catalog.dto.CategoryResponse;
import com.b2bautomation.catalog.dto.CreateCategoryRequest;
import com.b2bautomation.catalog.entity.Category;
import com.b2bautomation.catalog.repository.CategoryRepository;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CategoryServiceTest {

    private final CategoryRepository categoryRepository = mock(CategoryRepository.class);
    private final CategoryService categoryService = new CategoryService(categoryRepository);

    @Test
    void createsCategoryWithTrimmedNameAndDefaultActiveStatus() {
        CreateCategoryRequest request = new CreateCategoryRequest();
        request.setName("  Office Equipment  ");
        request.setDescription("Office products");
        request.setActive(null);

        when(categoryRepository.existsByNameIgnoreCase(request.getName())).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CategoryResponse response = categoryService.createCategory(request);

        assertThat(response.getName()).isEqualTo("Office Equipment");
        assertThat(response.getActive()).isTrue();
    }

    @Test
    void rejectsDuplicateCategoryName() {
        CreateCategoryRequest request = new CreateCategoryRequest();
        request.setName("Office Equipment");

        when(categoryRepository.existsByNameIgnoreCase("Office Equipment")).thenReturn(true);

        assertThatThrownBy(() -> categoryService.createCategory(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Category with this name already exists");
    }
}
