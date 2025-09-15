package org.acme;

import org.acme.client.AdvocuAuthClient;
import org.acme.model.AuthResponse;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import jakarta.inject.Singleton;

@Singleton
public class AdvocuAuthService {

    @RestClient
    AdvocuAuthClient authClient;

    @ConfigProperty(name = "advocu.client-id")
    String clientId;

    @ConfigProperty(name = "advocu.client-secret")
    String clientSecret;

    @ConfigProperty(name = "advocu.community-slug")
    String communitySlug;

    private String accessToken;
    private long tokenExpirationTime;

    public String getAccessToken() {
        if (accessToken != null && System.currentTimeMillis() < tokenExpirationTime) {
            return accessToken;
        }

        AuthResponse authResponse = authClient.getAccessToken("client_credentials", clientId, clientSecret);
        tokenExpirationTime = System.currentTimeMillis() + (authResponse.getExpiresIn() * 1000) - 10000;
        accessToken = "Bearer " + authResponse.getAccessToken();

        return accessToken;
    }

    public String getCommunitySlug() {
        return communitySlug;
    }
}