package org.acme;

import java.util.List;

import org.acme.model.Activity;
import org.acme.model.MemberProfile;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * REST endpoint for cache management and data access.
 */
@Path("/cache")
public class CacheResource {

    @Inject
    CacheService cacheService;

    /**
     * Get all cached member profiles (Docker captains).
     */
    @GET
    @Path("/members")
    @Produces(MediaType.APPLICATION_JSON)
    public List<MemberProfile> getMemberProfiles() {
        return cacheService.getMemberProfiles();
    }

    /**
     * Get a specific member profile by user ID.
     */
    @GET
    @Path("/members/{userId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getMemberProfile(@PathParam("userId") String userId) {
        MemberProfile profile = cacheService.getMemberProfile(userId);
        if (profile != null) {
            return Response.ok(profile).build();
        } else {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("Member profile not found for userId: " + userId)
                    .build();
        }
    }

    /**
     * Get all cached activities.
     */
    @GET
    @Path("/activities")
    @Produces(MediaType.APPLICATION_JSON)
    public List<Activity> getActivities(@QueryParam("type") String type, 
                                       @QueryParam("userId") String userId) {
        if (type != null) {
            return cacheService.getActivitiesByType(type);
        } else if (userId != null) {
            return cacheService.getActivitiesByUser(userId);
        } else {
            return cacheService.getActivities();
        }
    }

    /**
     * Force refresh of member profiles cache.
     */
    @POST
    @Path("/refresh/members")
    @Produces(MediaType.TEXT_PLAIN)
    public Response refreshMemberProfiles() {
        try {
            cacheService.refreshMemberProfiles();
            return Response.ok("Member profiles cache refreshed successfully").build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error refreshing member profiles cache: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Force refresh of activities cache.
     */
    @POST
    @Path("/refresh/activities")
    @Produces(MediaType.TEXT_PLAIN)
    public Response refreshActivities() {
        try {
            cacheService.refreshActivities();
            return Response.ok("Activities cache refreshed successfully").build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error refreshing activities cache: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Force refresh of both caches.
     */
    @POST
    @Path("/refresh/all")
    @Produces(MediaType.TEXT_PLAIN)
    public Response refreshAllCaches() {
        try {
            cacheService.refreshMemberProfiles();
            cacheService.refreshActivities();
            return Response.ok("All caches refreshed successfully").build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity("Error refreshing caches: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Get cache statistics.
     */
    @GET
    @Path("/stats")
    @Produces(MediaType.APPLICATION_JSON)
    public CacheService.CacheStats getCacheStats() {
        return cacheService.getCacheStats();
    }
}