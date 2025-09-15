package org.acme.client;

import java.util.List;

import org.acme.model.Activity;
import org.acme.model.ActivitiesResponse;
import org.acme.model.MemberProfilesResponse;
import org.eclipse.microprofile.rest.client.annotation.ClientHeaderParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

/**
 * REST client for the Advocu API endpoints.
 */
@RegisterRestClient(configKey = "advocu-api")
@ClientHeaderParam(name = "Content-Type", value = "application/json")
public interface AdvocuApiClient {
    
    /**
     * Get all member profiles from the community.
     * 
     * @param communitySlug The community slug
     * @param page The page number (optional, default 0)
     * @param size The page size (optional, default 10, max 100)
     * @param authHeader The authorization header with the access token
     * @return The response containing the member profiles
     */
    @GET
    @Path("/api/v1/{communitySlug}/member-profiles")
    @Produces(MediaType.APPLICATION_JSON)
    @ClientHeaderParam(name = "Authorization", value = "{authHeader}")
    MemberProfilesResponse getMemberProfiles(
            @PathParam("communitySlug") String communitySlug,
            @QueryParam("page") Integer page,
            @QueryParam("size") Integer size,
            String authHeader);
    
    /**
     * Get all activities from the community.
     * 
     * @param communitySlug The community slug
     * @param from The start date (optional, inclusive)
     * @param to The end date (optional, exclusive)
     * @param page The page number (optional, default 0)
     * @param size The page size (optional, default 10, max 100)
     * @param updatedAfter Filter activities updated after this date (optional)
     * @param authHeader The authorization header with the access token
     * @return The response containing the list of activities
     */
    @GET
    @Path("/api/v1/{communitySlug}/activities")
    @Produces(MediaType.APPLICATION_JSON)
    @ClientHeaderParam(name = "Authorization", value = "{authHeader}")
    ActivitiesResponse getActivities(
            @PathParam("communitySlug") String communitySlug,
            @QueryParam("from") String from,
            @QueryParam("to") String to,
            @QueryParam("page") Integer page,
            @QueryParam("size") Integer size,
            @QueryParam("updatedAfter") String updatedAfter,
            String authHeader);
}