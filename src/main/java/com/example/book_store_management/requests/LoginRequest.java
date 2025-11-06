package com.example.book_store_management.requests;

import com.example.book_store_management.validators.EmailOrPhone;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginRequest {

    @JsonProperty("login_identifier")
    @NotBlank(message = "Login identifier cannot be blank")
    @EmailOrPhone(message = "Login identifier must be a valid email or phone number")
    private String identifier;

    @NotBlank(message = "Password cannot be blank")
    private String password;
}
