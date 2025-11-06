package com.example.book_store_management.services.impl;

import com.example.book_store_management.entities.Author;
import com.example.book_store_management.entities.Book;
import com.example.book_store_management.entities.Category;
import com.example.book_store_management.entities.Publisher;
import com.example.book_store_management.exceptions.DataNotFoundException;
import com.example.book_store_management.exceptions.DuplicateResourceException;
import com.example.book_store_management.repositories.IAuthorRepository;
import com.example.book_store_management.repositories.IBookRepository;
import com.example.book_store_management.repositories.ICategoryRepository;
import com.example.book_store_management.repositories.IPublisherRepository;
import com.example.book_store_management.requests.book.CreateBookRequest;
import com.example.book_store_management.responses.book.CreateBookResponse;
import com.example.book_store_management.responses.book.GetBooksResponse;
import com.example.book_store_management.services.IBookService;
import com.example.book_store_management.specifications.BookSpecification;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BookService implements IBookService {

    IBookRepository bookRepository;
    IAuthorRepository authorRepository;
    IPublisherRepository publisherRepository;
    ICategoryRepository categoryRepository;

    @Override
    @Transactional
    public CreateBookResponse createBook(CreateBookRequest request) {

        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new DuplicateResourceException("Book's isbn already exists.");
        }
        if (bookRepository.existsByTitle(request.getTitle())) {
            throw new DuplicateResourceException("Book's title already exists.");
        }

        Author author = authorRepository.findById(request.getAuthorId())
                .orElseThrow(() -> new DataNotFoundException("Author not found"));

        Publisher publisher = publisherRepository.findById(request.getPublisherId())
                .orElseThrow(() -> new DataNotFoundException("Publisher not found"));

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new DataNotFoundException("Category not found"));

        Book newBook = Book.builder()
                .title(request.getTitle())
                .isbn(request.getIsbn())
                .author(author)
                .publisher(publisher)
                .category(category)
                .description(request.getDescription())
                .coverImageUrl(request.getCoverImageUrl())
                .publicationYear(request.getPublicationYear())
                .quantity_total(request.getQuantityTotal())
                .quantity_available(request.getQuantityTotal())
                .build();
        bookRepository.save(newBook);

        return CreateBookResponse.createBookResponse(newBook);
    }

    @Override
    public Page<GetBooksResponse> getAllBooks(String title, String isbn, Long categoryId, Long authorId, Long publisherId, Pageable pageable) {
        // Sử dụng Specification để xây dựng điều kiện truy vấn động
        Specification<Book> spec = Specification.where(null);

        if (title != null && !title.isEmpty()) {
            spec = spec.and(BookSpecification.hasTitle(title));
        }
        if (isbn != null && !isbn.isEmpty()) {
            spec = spec.and(BookSpecification.hasIsbn(isbn));
        }
        if (categoryId != null) {
            spec = spec.and(BookSpecification.hasCategoryId(categoryId));
        }
        if (authorId != null) {
            spec = spec.and(BookSpecification.hasAuthorId(authorId));
        }
        if (publisherId != null) {
            spec = spec.and(BookSpecification.hasPublisherId(publisherId));
        }

        // Gọi repository với Specification và Pageable
        Page<Book> bookPage = bookRepository.findAll(spec, pageable);
        return bookPage.map(GetBooksResponse::fromBook);
    }

    @Override
    public GetBooksResponse getBookById(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new DataNotFoundException("Book not found"));

        return GetBooksResponse.fromBook(book);
    }
}
