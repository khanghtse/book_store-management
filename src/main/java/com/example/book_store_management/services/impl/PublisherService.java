package com.example.book_store_management.services.impl;

import com.example.book_store_management.entities.Publisher;
import com.example.book_store_management.exceptions.DuplicateResourceException;
import com.example.book_store_management.repositories.IPublisherRepository;
import com.example.book_store_management.requests.publisher.CreatePublisherRequest;
import com.example.book_store_management.responses.publisher.CreatePublisherResponse;
import com.example.book_store_management.services.IPublisherService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PublisherService implements IPublisherService {

    IPublisherRepository publisherRepository;

    @Override
    public CreatePublisherResponse createPublisher(CreatePublisherRequest request) {
        if (publisherRepository.existsByPublisherName(request.getPublisherName())) {
            throw new DuplicateResourceException("Publisher name already exists.");
        }

        Publisher newPublisher = Publisher.builder()
                .publisherName(request.getPublisherName())
                .build();
        publisherRepository.save(newPublisher);
        return CreatePublisherResponse.builder()
                .publisherId(newPublisher.getId())
                .publisherName(newPublisher.getPublisherName())
                .build();
    }
}
