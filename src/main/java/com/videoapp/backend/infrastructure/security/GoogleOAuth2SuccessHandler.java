package com.videoapp.backend.infrastructure.security;

import com.videoapp.backend.domain.model.User;
import com.videoapp.backend.domain.port.TokenProviderPort;
import com.videoapp.backend.domain.port.UserRepositoryPort;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDateTime;

@Component
public class GoogleOAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private static final Logger log = LoggerFactory.getLogger(GoogleOAuth2SuccessHandler.class);

    private final UserRepositoryPort userRepository;
    private final TokenProviderPort tokenProvider;
    private final OAuth2AuthorizedClientService authorizedClientService;
    private final GoogleDriveTokenStore googleDriveTokenStore;
    private final String frontendUrl;

    public GoogleOAuth2SuccessHandler(
            UserRepositoryPort userRepository,
            TokenProviderPort tokenProvider,
            OAuth2AuthorizedClientService authorizedClientService,
            GoogleDriveTokenStore googleDriveTokenStore,
            @Value("${app.frontend.url}") String frontendUrl
    ) {
        this.userRepository = userRepository;
        this.tokenProvider = tokenProvider;
        this.authorizedClientService = authorizedClientService;
        this.googleDriveTokenStore = googleDriveTokenStore;
        this.frontendUrl = frontendUrl;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException {
        OAuth2User oauthUser = (OAuth2User) authentication.getPrincipal();
        String email = oauthUser.getAttribute("email");
        String fullName = oauthUser.getAttribute("name");
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase();
        log.info("Google SSO completed for email={}", normalizedEmail);

        User user = userRepository.findByEmail(normalizedEmail)
                .orElse(null);

        if (user == null) {
            redirectWithError(response, "Tu cuenta de Google no está autorizada en IrmaosVideo");
            return;
        }

        if (!user.active()) {
            redirectWithError(response, "Tu usuario está inactivo");
            return;
        }

        storeGoogleAccessToken(authentication, normalizedEmail);

        User syncedUser = userRepository.save(new User(
                user.id(),
                fullName == null || fullName.isBlank() ? user.fullName() : fullName,
                user.email(),
                user.password(),
                user.role(),
                true,
                user.createdAt(),
                LocalDateTime.now()
        ));

        String redirectUrl = UriComponentsBuilder.fromUriString(frontendUrl + "/auth/callback")
                .queryParam("token", tokenProvider.generateAccessToken(syncedUser))
                .queryParam("userId", syncedUser.id())
                .queryParam("fullName", syncedUser.fullName())
                .queryParam("email", syncedUser.email())
                .queryParam("role", syncedUser.role().name().name())
                .build()
                .encode()
                .toUriString();

        response.sendRedirect(redirectUrl);
    }

    private void storeGoogleAccessToken(Authentication authentication, String email) {
        if (!(authentication instanceof OAuth2AuthenticationToken oauthToken)) {
            return;
        }

        OAuth2AuthorizedClient authorizedClient = authorizedClientService.loadAuthorizedClient(
                oauthToken.getAuthorizedClientRegistrationId(),
                oauthToken.getName()
        );

        if (authorizedClient != null) {
            googleDriveTokenStore.save(email, authorizedClient.getAccessToken());
        }
    }

    private void redirectWithError(HttpServletResponse response, String message) throws IOException {
        String redirectUrl = UriComponentsBuilder.fromUriString(frontendUrl + "/login")
                .queryParam("error", message)
                .build()
                .encode()
                .toUriString();
        response.sendRedirect(redirectUrl);
    }
}
