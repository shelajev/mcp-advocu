package org.acme;

import org.acme.client.AdvocuAuthClient;
import org.acme.model.AuthResponse;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import jakarta.inject.Singleton;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;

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

        try {
            AuthResponse authResponse = authClient.getAccessToken("client_credentials", clientId, clientSecret);
            tokenExpirationTime = System.currentTimeMillis() + (authResponse.getExpiresIn() * 1000L) - 10000;
            accessToken = "Bearer " + authResponse.getAccessToken();
        } catch (WebApplicationException e) {
            throw new IllegalStateException("Advocu OAuth request returned HTTP " + e.getResponse().getStatus());
        } catch (ProcessingException e) {
            throw new IllegalStateException("Could not read OAuth token from Advocu");
        }

        return accessToken;
    }

    public String getCommunitySlug() {
        return communitySlug;
    }
}
