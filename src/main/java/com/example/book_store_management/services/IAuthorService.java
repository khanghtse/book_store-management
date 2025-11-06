package com.example.book_store_management.services;

import com.example.book_store_management.requests.author.CreateAuthorRequest;
import com.example.book_store_management.responses.author.CreateAuthorResponse;

public interface IAuthorService {

    CreateAuthorResponse createAuthor(CreateAuthorRequest request);
}
