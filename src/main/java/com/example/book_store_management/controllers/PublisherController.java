package com.example.book_store_management.controllers;

import com.example.book_store_management.requests.publisher.CreatePublisherRequest;
import com.example.book_store_management.responses.ResponseApi;
import com.example.book_store_management.services.IPublisherService;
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
@RequestMapping("/api/v1/publishers")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PublisherController {

    IPublisherService publisherService;

    @PostMapping("/create")
    //@PreAuthorize("hasAnyAuthority('ROLE_MEMBER')")
    public ResponseEntity<ResponseApi> createPublisher(@RequestBody CreatePublisherRequest request) {
        return ResponseEntity.ok(ResponseApi.builder()
                .data(publisherService.createPublisher(request))
                .message("Create publisher successfully")
                .status(HttpStatus.CREATED)
                .build());
    }
}
