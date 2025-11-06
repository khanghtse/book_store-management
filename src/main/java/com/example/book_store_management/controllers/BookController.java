package com.example.book_store_management.controllers;

import com.example.book_store_management.requests.book.CreateBookRequest;
import com.example.book_store_management.responses.ResponseApi;
import com.example.book_store_management.services.IBookService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/books")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BookController {

    IBookService bookService;

    @PostMapping("/create")
    public ResponseEntity<ResponseApi> createBook(@RequestBody CreateBookRequest request) {
        return ResponseEntity.ok(ResponseApi.builder()
                .data(bookService.createBook(request))
                .message("Create book successfully")
                .status(HttpStatus.CREATED)
                .build());
    }

    @GetMapping("/get-all")
    public ResponseEntity<ResponseApi> getAllBooks(@RequestParam(required = false) String title,
                                                   @RequestParam(required = false) String isbn,
                                                   @RequestParam(required = false) Long categoryId,
                                                   @RequestParam(required = false) Long authorId,
                                                   @RequestParam(required = false) Long publisherId,
                                                   Pageable pageable) {
        return ResponseEntity.ok(ResponseApi.builder()
                .status(HttpStatus.OK)
                .message("Get all books successfully")
                .data(bookService.getAllBooks(title, isbn, categoryId, authorId, publisherId, pageable))
                .build());

    }

    @GetMapping("/get-by-id/{bookId}")
    public ResponseEntity<ResponseApi> getBookById(@PathVariable Long bookId) {
        return ResponseEntity.ok(ResponseApi.builder()
                .status(HttpStatus.OK)
                .message("Get book by id successfully")
                .data(bookService.getBookById(bookId))
                .build());
    }
}
