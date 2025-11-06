package com.example.book_store_management.repositories;

import com.example.book_store_management.entities.Token;
import com.example.book_store_management.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ITokenRepository extends JpaRepository<Token, Long> {
    Optional<Token> findByUser(User user);

    Optional<Token> findByToken(String token);



    Optional<Token> findByUserId(Long userId);
    Token findByRefreshToken(String token);

    void deleteByUser(User user);
}
