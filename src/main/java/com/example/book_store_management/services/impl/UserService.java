package com.example.book_store_management.services.impl;

import com.example.book_store_management.components.JwtTokenUtils;
import com.example.book_store_management.entities.Role;
import com.example.book_store_management.entities.Token;
import com.example.book_store_management.entities.User;
import com.example.book_store_management.enums.AuthProvider;
import com.example.book_store_management.exceptions.DataNotFoundException;
import com.example.book_store_management.exceptions.DuplicateResourceException;
import com.example.book_store_management.repositories.IRoleRepository;
import com.example.book_store_management.repositories.ITokenRepository;
import com.example.book_store_management.repositories.IUserRepository;
import com.example.book_store_management.requests.LoginRequest;
import com.example.book_store_management.requests.RegisterUserRequest;
import com.example.book_store_management.responses.LoginResponse;
import com.example.book_store_management.services.ITokenService;
import com.example.book_store_management.services.IUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService implements IUserService {
    private final IUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final IRoleRepository roleRepository;
    private final JwtTokenUtils jwtTokenUtils;
    private final AuthenticationManager authenticationManager;
    private final ITokenService tokenService;
    private final ITokenRepository tokenRepository;

    @Override
    @Transactional
    public void registerUser(@Valid RegisterUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email already exists.");
        }

        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new DuplicateResourceException("Phone number already exists.");
        }

        if (!request.getPassword().equals(request.getRetypePassword())) {
            throw new IllegalArgumentException("Password and retype password do not match.");
        }

        Role role = null;
        if (request.getRoleId() != null) {
            role = roleRepository.findById(request.getRoleId()).orElse(null);
        }
        User user = User.builder()
                .phoneNumber(request.getPhoneNumber())
                .fullName(request.getFullName())
                .email(request.getEmail())
                .address(request.getAddress())
                .password(passwordEncoder.encode(request.getPassword()))
                .authProvider(AuthProvider.LOCAL)
                .role(role)
                .build();
        userRepository.save(user);
    }

    @Override
    @Transactional
    public LoginResponse login(LoginRequest loginRequest, HttpServletRequest request) {

        String loginIdentifier = loginRequest.getIdentifier();
        User existingUser = userRepository.findByEmailOrPhoneNumber(loginIdentifier, loginIdentifier)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with identifier: " + loginIdentifier));

        if (!passwordEncoder.matches(loginRequest.getPassword(), existingUser.getPassword())) {
            throw new BadCredentialsException("Invalid password");
        }

        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                loginIdentifier, loginRequest.getPassword(), existingUser.getAuthorities());
        authenticationManager.authenticate(authenticationToken);
        String accessToken = jwtTokenUtils.generateAccessToken(existingUser);
        String userAgent = request.getHeader("User-Agent");

        User userDetail = getUserDetailsFromToken(accessToken);

        Token token = tokenService.addToken(userDetail, accessToken, isMobileDevice(userAgent));

        return LoginResponse.builder()
                .userId(existingUser.getId())
                .fullName(existingUser.getFullName())
                .email(existingUser.getEmail())
                .phoneNumber(existingUser.getPhoneNumber())
                .role(existingUser.getRole().getRoleName())
                .accessToken(accessToken)
                .refreshToken(token.getRefreshToken())
                .build();
    }

    @Override
    public User getUserDetailsFromRefreshToken(String refreshToken) throws Exception {
        Token existingToken = tokenRepository.findByRefreshToken(refreshToken);
        return getUserDetailsFromToken(existingToken.getToken());
    }

    private boolean isMobileDevice(String userAgent) {
        return userAgent.toLowerCase().contains("mobile");
    }

    private User getUserDetailsFromToken(String token) throws DataNotFoundException {
        if (jwtTokenUtils.isTokenExpired(token)) {
            throw new DataNotFoundException("Token is expired");
        }

        Map<String, String> identifiers = jwtTokenUtils.extractIdentifier(token);
        if (identifiers == null || (identifiers.get("email") == null && identifiers.get("phoneNumber") == null)) {
            throw new DataNotFoundException("Identifier not found in token");
        }

        String emailOrPhone = identifiers.get("email") != null ? identifiers.get("email") : identifiers.get("phoneNumber");
        Optional<User> user = userRepository.findByEmailOrPhoneNumber(emailOrPhone, emailOrPhone);

        return user.orElseThrow(() -> {
            return new DataNotFoundException("User not found");
        });
    }
}
