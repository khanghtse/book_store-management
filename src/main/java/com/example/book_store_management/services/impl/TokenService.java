package com.example.book_store_management.services.impl;

import com.example.book_store_management.components.JwtTokenUtils;
import com.example.book_store_management.entities.Token;
import com.example.book_store_management.entities.User;
import com.example.book_store_management.exceptions.DataNotFoundException;
import com.example.book_store_management.exceptions.ExpiredTokenException;
import com.example.book_store_management.repositories.ITokenRepository;
import com.example.book_store_management.services.ITokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TokenService implements ITokenService {

    @Value("${jwt.expiration}")
    private int expiration; //save to an environment variable
    @Value("${jwt.expiration-refresh-token}")
    private int expirationRefreshToken;

    private final ITokenRepository tokenRepository;
    private final JwtTokenUtils jwtTokenUtils;


    @Override
    @Transactional
    public Token addToken(User user, String token, boolean isMobileDevice) {
        tokenRepository.deleteByUser(user);

        Optional<Token> existingToken = tokenRepository.findByUser(user);
        if (existingToken.isPresent()) {
            throw new IllegalStateException("Token cũ chưa được xóa cho user_id: " + user.getId());
        }
        long expirationInSeconds = expiration;
        LocalDateTime expirationDateTime = LocalDateTime.now().plusSeconds(expirationInSeconds);
        Token newToken = Token.builder()
                .user(user)
                .token(token)
                .revoked(false)
                .expired(false)
                .tokenType("Bearer")
                .expirationDate(expirationDateTime)
                .isMobile(isMobileDevice)
                .build();
        newToken.setRefreshToken(UUID.randomUUID().toString());
        //newToken.setRefreshToken(jwtTokenUtils.generateRefreshToken(user));
        newToken.setRefreshExpirationDate(LocalDateTime.now().plusSeconds(expirationRefreshToken));
        tokenRepository.save(newToken);
        return newToken;
    }

    @Override
    public Token refreshToken(String refreshToken, User user) throws Exception {
        Token existingToken = tokenRepository.findByRefreshToken(refreshToken);
        if (existingToken == null) {
            throw new DataNotFoundException("Refresh token does not exist");
        }
        if (existingToken.getRefreshExpirationDate().isBefore(LocalDateTime.now())) {
            tokenRepository.delete(existingToken);
            throw new ExpiredTokenException("Refresh token is expired");
        }
        String token = jwtTokenUtils.generateAccessToken(user);
        LocalDateTime expirationDateTime = LocalDateTime.now().plusSeconds(expiration);
        existingToken.setExpirationDate(expirationDateTime);
        existingToken.setToken(token);
        existingToken.setRefreshToken(UUID.randomUUID().toString());
        existingToken.setRefreshExpirationDate(LocalDateTime.now().plusSeconds(expirationRefreshToken));
        existingToken = tokenRepository.save(existingToken);
        return existingToken;
    }

    @Override
    public void deleteToken(String token) {
        tokenRepository.findByToken(token).ifPresentOrElse(
            tokenRepository::delete,
            () -> { throw new DataNotFoundException("Token not found."); }
        );
    }
}
