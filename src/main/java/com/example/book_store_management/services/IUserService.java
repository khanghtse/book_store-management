package com.example.book_store_management.services;

import com.example.book_store_management.entities.User;
import com.example.book_store_management.requests.LoginRequest;
import com.example.book_store_management.requests.RegisterUserRequest;
import com.example.book_store_management.responses.LoginResponse;
import jakarta.servlet.http.HttpServletRequest;

public interface IUserService {
    void registerUser(RegisterUserRequest request);
    LoginResponse login(LoginRequest loginRequest, HttpServletRequest request);
    User getUserDetailsFromRefreshToken(String refreshToken) throws Exception;
}
