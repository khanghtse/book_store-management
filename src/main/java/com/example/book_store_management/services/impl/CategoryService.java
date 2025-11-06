package com.example.book_store_management.services.impl;

import com.example.book_store_management.entities.Category;
import com.example.book_store_management.exceptions.DuplicateResourceException;
import com.example.book_store_management.repositories.ICategoryRepository;
import com.example.book_store_management.requests.category.CreateCategoryRequest;
import com.example.book_store_management.responses.category.CreateCategoryResponse;
import com.example.book_store_management.services.ICategoryService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CategoryService implements ICategoryService {

    ICategoryRepository categoryRepository;


    @Override
    public CreateCategoryResponse createCategory(CreateCategoryRequest request) {

        if (categoryRepository.existsByCategoryName(request.getCategoryName())) {
            throw new DuplicateResourceException("Category name already exists.");
        }

        Category newCategory = Category.builder()
                .categoryName(request.getCategoryName())
                .build();
        categoryRepository.save(newCategory);
        return CreateCategoryResponse.builder()
                .categoryId(newCategory.getId())
                .categoryName(newCategory.getCategoryName())
                .build();

    }
}
