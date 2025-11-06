package com.example.book_store_management.responses.book;

import com.example.book_store_management.entities.Author;
import com.example.book_store_management.entities.Book;
import com.example.book_store_management.entities.Category;
import com.example.book_store_management.entities.Publisher;
import com.example.book_store_management.responses.author.CreateAuthorResponse;
import com.example.book_store_management.responses.category.CreateCategoryResponse;
import com.example.book_store_management.responses.publisher.CreatePublisherResponse;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateBookResponse {

    Long bookId;
    String title;
    String isbn;
    String description;
    String coverImageUrl;
    Integer publicationYear;
    Integer quantityTotal;
    Integer quantityAvailable;
    CreateAuthorResponse author;
    CreatePublisherResponse publisher;
    CreateCategoryResponse category;

    public static CreateBookResponse createBookResponse(Book book) {

        return CreateBookResponse.builder()
                .bookId(book.getId())
                .title(book.getTitle())
                .coverImageUrl(book.getCoverImageUrl())
                .isbn(book.getIsbn())
                .description(book.getDescription())
                .publicationYear(book.getPublicationYear())
                .quantityTotal(book.getQuantity_total())
                .quantityAvailable(book.getQuantity_available())
                .author(CreateAuthorResponse.builder()
                        .authorId(book.getAuthor().getId())
                        .authorName(book.getAuthor().getAuthorName())
                        .build())
                .publisher(CreatePublisherResponse.builder()
                        .publisherId(book.getPublisher().getId())
                        .publisherName(book.getPublisher().getPublisherName())
                        .build())
                .category(CreateCategoryResponse.builder()
                        .categoryId(book.getCategory().getId())
                        .categoryName(book.getCategory().getCategoryName())
                        .build())
                .build();
    }
}
