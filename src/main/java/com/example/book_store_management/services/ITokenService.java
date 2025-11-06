package com.example.book_store_management.services;

import com.example.book_store_management.entities.Token;
import com.example.book_store_management.entities.User;

public interface ITokenService {
    Token addToken(User user, String token, boolean isMobileDevice);
    Token refreshToken(String refreshToken, User user) throws Exception;
    void deleteToken(String token);
}
