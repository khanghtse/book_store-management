package com.example.book_store_management.services;

import com.example.book_store_management.requests.book.CreateBookRequest;
import com.example.book_store_management.responses.book.CreateBookResponse;
import com.example.book_store_management.responses.book.GetBooksResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface IBookService {

    CreateBookResponse createBook(CreateBookRequest request);

    Page<GetBooksResponse> getAllBooks(String title, String isbn, Long categoryId, Long authorId, Long publisherId, Pageable pageable);

    GetBooksResponse getBookById(Long bookId);

}
