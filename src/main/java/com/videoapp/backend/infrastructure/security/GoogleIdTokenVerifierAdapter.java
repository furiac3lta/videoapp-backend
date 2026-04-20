package com.videoapp.backend.infrastructure.security;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.videoapp.backend.domain.exception.DomainException;
import com.videoapp.backend.domain.exception.UnauthorizedException;
import com.videoapp.backend.domain.model.GoogleUserInfo;
import com.videoapp.backend.domain.port.GoogleIdentityPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;

@Component
public class GoogleIdTokenVerifierAdapter implements GoogleIdentityPort {

    private final String clientId;

    public GoogleIdTokenVerifierAdapter(@Value("${app.google-auth.client-id}") String clientId) {
        this.clientId = clientId;
    }

    @Override
    public GoogleUserInfo verify(String idToken) {
        if (clientId == null || clientId.isBlank()) {
            throw new DomainException("GOOGLE_CLIENT_ID no está configurado en el backend");
        }

        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance())
                    .setAudience(List.of(clientId))
                    .build();

            GoogleIdToken googleIdToken = verifier.verify(idToken);
            if (googleIdToken == null) {
                throw new UnauthorizedException("El token de Google no es válido");
            }

            GoogleIdToken.Payload payload = googleIdToken.getPayload();
            Boolean emailVerified = (Boolean) payload.get("email_verified");
            if (!Boolean.TRUE.equals(emailVerified)) {
                throw new UnauthorizedException("La cuenta de Google no tiene email verificado");
            }

            return new GoogleUserInfo(
                    payload.getEmail(),
                    (String) payload.get("name"),
                    true
            );
        } catch (GeneralSecurityException | IOException exception) {
            throw new UnauthorizedException("No se pudo validar el token de Google");
        }
    }
}
