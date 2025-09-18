package com.haven.security;

import com.haven.model.User;
import com.haven.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
        String registrationId = resolveRegistrationId(request);

        String email = extractEmail(oauthUser, registrationId);
        String name = extractName(oauthUser);
        String avatarUrl = extractAvatar(oauthUser, registrationId);
        String providerId = extractProviderId(oauthUser, registrationId);

        User user = userRepository.findByOauthProviderAndOauthProviderId(registrationId, providerId)
                .orElseGet(() -> userRepository.findByEmail(email)
                        .map(existing -> {
                            existing.setOauthProvider(registrationId);
                            existing.setOauthProviderId(providerId);
                            if (existing.getAvatarUrl() == null) existing.setAvatarUrl(avatarUrl);
                            return userRepository.save(existing);
                        })
                        .orElseGet(() -> {
                            String username = generateUniqueUsername(name);
                            return userRepository.save(User.builder()
                                    .email(email)
                                    .username(username)
                                    .avatarUrl(avatarUrl)
                                    .oauthProvider(registrationId)
                                    .oauthProviderId(providerId)
                                    .build());
                        }));

        String token = jwtUtil.generateToken(user.getId(), user.getEmail());
        String redirectUrl = UriComponentsBuilder.fromUriString(frontendUrl + "/auth/callback")
                .queryParam("token", token)
                .build().toUriString();

        getRedirectStrategy().sendRedirect(request, response, redirectUrl);
    }

    private String resolveRegistrationId(HttpServletRequest request) {
        String uri = request.getRequestURI();
        if (uri.contains("github")) return "github";
        if (uri.contains("google")) return "google";
        return "unknown";
    }

    private String extractEmail(OAuth2User user, String provider) {
        if ("github".equals(provider)) {
            Object email = user.getAttribute("email");
            return email != null ? email.toString() : user.getAttribute("login") + "@github.local";
        }
        return user.getAttribute("email");
    }

    private String extractName(OAuth2User user) {
        String name = user.getAttribute("name");
        if (name == null) name = user.getAttribute("login");
        return name != null ? name : "user";
    }

    private String extractAvatar(OAuth2User user, String provider) {
        if ("github".equals(provider)) return user.getAttribute("avatar_url");
        Map<String, Object> picture = user.getAttribute("picture");
        return picture != null ? picture.toString() : null;
    }

    private String extractProviderId(OAuth2User user, String provider) {
        if ("github".equals(provider)) {
            Object id = user.getAttribute("id");
            return id != null ? id.toString() : null;
        }
        return user.getAttribute("sub");
    }

    private String generateUniqueUsername(String base) {
        String slug = base.toLowerCase().replaceAll("[^a-z0-9]", "").substring(0, Math.min(base.length(), 20));
        if (slug.isEmpty()) slug = "user";
        String candidate = slug;
        while (userRepository.existsByUsername(candidate)) {
            candidate = slug + UUID.randomUUID().toString().substring(0, 4);
        }
        return candidate;
    }
}
