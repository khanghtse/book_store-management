package com.example.book_store_management.responses.category;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateCategoryResponse {

    Long categoryId;
    String categoryName;
}
