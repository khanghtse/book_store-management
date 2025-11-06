package com.example.book_store_management.components;

import com.example.book_store_management.entities.Role;
import com.example.book_store_management.entities.User;
import com.example.book_store_management.enums.AuthProvider;
import com.example.book_store_management.repositories.IRoleRepository;
import com.example.book_store_management.repositories.IUserRepository;
import com.example.book_store_management.services.ITokenService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {
    private final IUserRepository userRepository;
    private final IRoleRepository roleRepository;
    private final JwtTokenUtils jwtTokenUtils;
    private final ITokenService tokenService;

    @Value("${app.oauth2.redirect-uri}")
    private String redirectUri;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException, IOException {
        DefaultOAuth2User oAuth2User = (DefaultOAuth2User) authentication.getPrincipal();
        String email = oAuth2User.getAttribute("email");
        String name = oAuth2User.getAttribute("name");
        String avatar = oAuth2User.getAttribute("avatar_url"); // GitHub
        if (avatar == null) {
            avatar = oAuth2User.getAttribute("picture"); // Google
        }

        // Tìm hoặc tạo người dùng mới
        Optional<User> userOptional = userRepository.findByEmail(email);
        User user;
        if (userOptional.isPresent()) {
            user = userOptional.get();
            // Cập nhật thông tin nếu cần
            user.setFullName(name);
            user.setAvatar(avatar);
            userRepository.save(user);
        } else {
            // Lấy role mặc định, ví dụ là STAFF
            Role defaultRole = roleRepository.findByRoleName(Role.MEMBER);
            user = User.builder()
                    .email(email)
                    .fullName(name)
                    .avatar(avatar)
                    .role(defaultRole)
                    .active(true)
                    .authProvider(AuthProvider.GOOGLE) // Cần xác định provider, ví dụ.
                    .build();
            userRepository.save(user);
        }

        // Tạo JWT Token
        String accessToken = jwtTokenUtils.generateAccessToken(user);
        String userAgent = request.getHeader("User-Agent");
        tokenService.addToken(user, accessToken, userAgent.toLowerCase().contains("mobile"));

        // Redirect về frontend với token
        String targetUrl = UriComponentsBuilder.fromUriString(redirectUri)
                .queryParam("token", accessToken)
                .build().toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}

