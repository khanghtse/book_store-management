package com.example.book_store_management.controllers;

import com.example.book_store_management.requests.category.CreateCategoryRequest;
import com.example.book_store_management.responses.ResponseApi;
import com.example.book_store_management.services.ICategoryService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CategoryController {

    ICategoryService categoryService;

    @PostMapping("/create")
    //@PreAuthorize("hasAnyAuthority('ROLE_MEMBER')")
    public ResponseEntity<ResponseApi> createCategory(@RequestBody CreateCategoryRequest request) {
        return ResponseEntity.ok(ResponseApi.builder()
                .data(categoryService.createCategory(request))
                .message("Create category successfully")
                .status(HttpStatus.CREATED)
                .build());
    }
}
