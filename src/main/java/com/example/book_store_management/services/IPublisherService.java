package com.example.book_store_management.services;

import com.example.book_store_management.requests.publisher.CreatePublisherRequest;
import com.example.book_store_management.responses.publisher.CreatePublisherResponse;

public interface IPublisherService {

    CreatePublisherResponse createPublisher(CreatePublisherRequest request);
}
