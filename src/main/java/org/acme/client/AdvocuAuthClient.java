package org.acme.client;

import org.acme.model.AuthResponse;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.FormParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * REST client for the Advocu authentication API.
 */
@RegisterRestClient(configKey = "advocu-auth")
public interface AdvocuAuthClient {
    
    /**
     * Request an access token using client credentials.
     * 
     * @param grantType The grant type (should be "client_credentials")
     * @param clientId The client ID
     * @param clientSecret The client secret
     * @return The authentication response containing the access token
     */
    @POST
    @Consumes(MediaType.APPLICATION_FORM_URLENCODED)
    @Produces(MediaType.APPLICATION_JSON)
    AuthResponse getAccessToken(
            @FormParam("grant_type") String grantType,
            @FormParam("client_id") String clientId,
            @FormParam("client_secret") String clientSecret);
}