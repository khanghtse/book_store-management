package com.example.book_store_management.responses.publisher;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreatePublisherResponse {

    Long publisherId;
    String publisherName;
}
