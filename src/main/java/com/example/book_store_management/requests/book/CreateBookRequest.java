package com.example.book_store_management.requests.book;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateBookRequest {
    String title;
    String isbn;
    Long authorId;
    Long publisherId;
    Long categoryId;
    String description;
    String coverImageUrl;
    Integer publicationYear;
    Integer quantityTotal;
    //Integer quantityAvailable;
}
