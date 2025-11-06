package com.example.book_store_management.services.impl;

import com.example.book_store_management.entities.Author;
import com.example.book_store_management.exceptions.DuplicateResourceException;
import com.example.book_store_management.repositories.IAuthorRepository;
import com.example.book_store_management.repositories.IUserRepository;
import com.example.book_store_management.requests.author.CreateAuthorRequest;
import com.example.book_store_management.responses.author.CreateAuthorResponse;
import com.example.book_store_management.services.IAuthorService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthorService implements IAuthorService {

    IUserRepository userRepository;
    IAuthorRepository authorRepository;

    @Override
    public CreateAuthorResponse createAuthor(CreateAuthorRequest request) {
        if (authorRepository.existsByAuthorName(request.getAuthorName())) {
            throw new DuplicateResourceException("Author name already exists.");
        }

        Author newAuthor = Author.builder()
                .authorName(request.getAuthorName())
                .build();

        authorRepository.save(newAuthor);
        return CreateAuthorResponse.builder()
                .authorName(newAuthor.getAuthorName())
                .authorId(newAuthor.getId())
                .build();
    }
}
