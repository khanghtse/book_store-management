package com.example.book_store_management.controllers;

import com.example.book_store_management.requests.author.CreateAuthorRequest;
import com.example.book_store_management.responses.ResponseApi;
import com.example.book_store_management.responses.author.CreateAuthorResponse;
import com.example.book_store_management.services.IAuthorService;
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
@RequestMapping("api/v1/authors")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AuthorController {

    IAuthorService authorService;

    @PostMapping("/create")
    //@PreAuthorize("hasAnyAuthority('ROLE_MEMBER')")
    public ResponseEntity<ResponseApi> createAuthor(@RequestBody CreateAuthorRequest request) {
        CreateAuthorResponse response = authorService.createAuthor(request);
        return ResponseEntity.ok(ResponseApi.builder()
                .data(response)
                .message("Create author successfully")
                .status(HttpStatus.CREATED)
                .build());
    }
}
