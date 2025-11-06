package com.example.book_store_management.controllers;

import com.example.book_store_management.entities.Token;
import com.example.book_store_management.entities.User;
import com.example.book_store_management.exceptions.InvalidParamException;
import com.example.book_store_management.requests.LoginRequest;
import com.example.book_store_management.requests.RefreshTokenRequest;
import com.example.book_store_management.requests.RegisterUserRequest;
import com.example.book_store_management.responses.LoginResponse;
import com.example.book_store_management.responses.ResponseApi;
import com.example.book_store_management.services.ITokenService;
import com.example.book_store_management.services.IUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("${api.prefix}/auths")
@RequiredArgsConstructor
public class AuthController {
    private final IUserService userService;
    private final ITokenService tokenService;

    @PostMapping("/register")
    public ResponseEntity<ResponseApi> register(@Valid @RequestBody RegisterUserRequest request) {

        userService.registerUser(request);
        return ResponseEntity.ok(ResponseApi.builder()
                .data(null)
                .message("Register successfully")
                .status(HttpStatus.OK)
                .build());
    }

    @PostMapping("/login")
    public ResponseEntity<ResponseApi> login(@Valid @RequestBody LoginRequest loginRequest, HttpServletRequest request) throws Exception {

        try {
            return ResponseEntity.ok(ResponseApi.builder()
                    .data(userService.login(loginRequest, request))
                    .message("Login successfully")
                    .status(HttpStatus.OK)
                    .build());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ResponseApi.builder()
                    .data(null)
                    .message(e.getMessage())
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .build());
        }
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(
            @Valid @RequestBody RefreshTokenRequest refreshTokenDTO
    ) {
        try {
            User userDetail = userService.getUserDetailsFromRefreshToken(refreshTokenDTO.getRefreshToken());
            Token jwtToken = tokenService.refreshToken(refreshTokenDTO.getRefreshToken(), userDetail);
            return ResponseEntity.ok(LoginResponse.builder()
                    .accessToken(jwtToken.getToken())
                    .refreshToken(jwtToken.getRefreshToken())
                    .fullName(userDetail.getFullName())
                    .email(userDetail.getEmail())
                    .phoneNumber(userDetail.getPhoneNumber())
                    .role(userDetail.getRole().getRoleName())
                    .userId(userDetail.getId())
                    .build());

        } catch (Exception e) {
            String errorMessage = "Error occurred during token refresh: " + e.getMessage();
            ResponseApi errorResponse = ResponseApi.builder()
                    .status(HttpStatus.BAD_REQUEST)
                    .message(errorMessage)
                    .build();
            return ResponseEntity.badRequest().body(errorResponse);
        }

    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        try {
            String authorizationHeader = request.getHeader("Authorization");
            if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
                String token = authorizationHeader.substring(7);
                tokenService.deleteToken(token);
                return ResponseEntity.ok().body("Logout successful.");
            } else {
                return ResponseEntity.badRequest().body("No token provided.");
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("An error occurred during logout: " + e.getMessage());
        }
    }
}
