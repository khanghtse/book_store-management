package com.example.book_store_management.responses;

import lombok.*;
import org.springframework.http.HttpStatus;

@Data//toString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ResponseApi {
    private String message;
    private HttpStatus status;
    private Object data;
}
