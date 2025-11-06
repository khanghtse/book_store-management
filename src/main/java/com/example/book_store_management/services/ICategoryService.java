package com.example.book_store_management.services;

import com.example.book_store_management.requests.category.CreateCategoryRequest;
import com.example.book_store_management.responses.category.CreateCategoryResponse;

public interface ICategoryService {

    CreateCategoryResponse createCategory(CreateCategoryRequest request);
}
