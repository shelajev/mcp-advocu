package org.acme;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

import org.acme.client.AdvocuApiClient;
import org.acme.model.Activity;
import org.acme.model.ActivitiesResponse;
import org.acme.model.MemberProfile;
import org.acme.model.MemberProfilesResponse;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

/**
 * Service for caching Docker captains (member profiles) and activities data.
 * Provides local storage to avoid frequent API calls to Advocu.
 */
@ApplicationScoped
public class CacheService {

    @RestClient
    AdvocuApiClient apiClient;

    @Inject
    AdvocuAuthService authService;

    @ConfigProperty(name = "advocu.community-slug")
    String communitySlug;

    @ConfigProperty(name = "cache.refresh-interval-minutes", defaultValue = "30")
    int refreshIntervalMinutes;

    @ConfigProperty(name = "cache.page-size", defaultValue = "100")
    int pageSize;

    // Cache storage
    private final Map<String, MemberProfile> memberProfilesCache = new ConcurrentHashMap<>();
    private final Map<String, Activity> activitiesCache = new ConcurrentHashMap<>();
    
    // Cache metadata
    private volatile LocalDateTime memberProfilesLastRefresh;
    private volatile LocalDateTime activitiesLastRefresh;
    
    // Locks for thread-safe cache refresh
    private final ReentrantLock memberProfilesLock = new ReentrantLock();
    private final ReentrantLock activitiesLock = new ReentrantLock();

    @PostConstruct
    public void initialize() {
        System.out.println("Cache service initialized with refresh interval: " + refreshIntervalMinutes + " minutes");
        // Initial cache population will happen on first access
    }

    /**
     * Get all cached member profiles (Docker captains).
     * Refreshes cache if needed.
     */
    public List<MemberProfile> getMemberProfiles() {
        refreshMemberProfilesIfNeeded();
        return new ArrayList<>(memberProfilesCache.values());
    }

    /**
     * Get a specific member profile by user ID.
     */
    public MemberProfile getMemberProfile(String userId) {
        refreshMemberProfilesIfNeeded();
        return memberProfilesCache.get(userId);
    }

    /**
     * Get all cached activities.
     * Refreshes cache if needed.
     */
    public List<Activity> getActivities() {
        refreshActivitiesIfNeeded();
        return new ArrayList<>(activitiesCache.values());
    }

    /**
     * Get activities filtered by type.
     */
    public List<Activity> getActivitiesByType(String type) {
        refreshActivitiesIfNeeded();
        return activitiesCache.values().stream()
                .filter(activity -> type.equals(activity.getType()))
                .toList();
    }

    /**
     * Get activities for a specific user.
     */
    public List<Activity> getActivitiesByUser(String userId) {
        refreshActivitiesIfNeeded();
        return activitiesCache.values().stream()
                .filter(activity -> activity.getReporter() != null && 
                       userId.equals(activity.getReporter().getUserId()))
                .toList();
    }

    /**
     * Force refresh of member profiles cache.
     */
    public void refreshMemberProfiles() {
        memberProfilesLock.lock();
        try {
            System.out.println("Refreshing member profiles cache...");
            memberProfilesCache.clear();
            
            String authHeader = authService.getAccessToken();
            int page = 0;
            boolean hasMoreData = true;
            int totalProfiles = 0;

            while (hasMoreData) {
                try {
                    MemberProfilesResponse response = apiClient.getMemberProfiles(
                            communitySlug, page, pageSize, authHeader);
                    
                    if (response.getContent() != null && !response.getContent().isEmpty()) {
                        for (MemberProfile profile : response.getContent()) {
                            if (profile.getUserId() != null) {
                                memberProfilesCache.put(profile.getUserId(), profile);
                                totalProfiles++;
                            }
                        }
                        
                        // Check if we have more pages
                        hasMoreData = response.getContent().size() == pageSize;
                        page++;
                    } else {
                        hasMoreData = false;
                    }
                } catch (Exception e) {
                    System.err.println("Error fetching member profiles page " + page + ": " + e.getMessage());
                    hasMoreData = false;
                }
            }

            memberProfilesLastRefresh = LocalDateTime.now();
            System.out.println("Member profiles cache refreshed. Total profiles: " + totalProfiles);
            
        } catch (Exception e) {
            System.err.println("Error refreshing member profiles cache: " + e.getMessage());
            e.printStackTrace();
        } finally {
            memberProfilesLock.unlock();
        }
    }

    /**
     * Force refresh of activities cache.
     */
    public void refreshActivities() {
        activitiesLock.lock();
        try {
            System.out.println("Refreshing activities cache...");
            activitiesCache.clear();
            
            String authHeader = authService.getAccessToken();
            int page = 0;
            boolean hasMoreData = true;
            int totalActivities = 0;

            while (hasMoreData) {
                try {
                    ActivitiesResponse response = apiClient.getActivities(
                            communitySlug, null, null, page, pageSize, null, authHeader);
                    
                    if (response.getContent() != null && !response.getContent().isEmpty()) {
                        for (Activity activity : response.getContent()) {
                            if (activity.getActivityId() != null) {
                                activitiesCache.put(activity.getActivityId(), activity);
                                totalActivities++;
                            }
                        }
                        
                        // Check if we have more pages
                        hasMoreData = response.getContent().size() == pageSize;
                        page++;
                    } else {
                        hasMoreData = false;
                    }
                } catch (Exception e) {
                    System.err.println("Error fetching activities page " + page + ": " + e.getMessage());
                    hasMoreData = false;
                }
            }

            activitiesLastRefresh = LocalDateTime.now();
            System.out.println("Activities cache refreshed. Total activities: " + totalActivities);
            
        } catch (Exception e) {
            System.err.println("Error refreshing activities cache: " + e.getMessage());
            e.printStackTrace();
        } finally {
            activitiesLock.unlock();
        }
    }

    /**
     * Check if member profiles cache needs refresh and refresh if necessary.
     */
    private void refreshMemberProfilesIfNeeded() {
        if (shouldRefreshMemberProfiles()) {
            refreshMemberProfiles();
        }
    }

    /**
     * Check if activities cache needs refresh and refresh if necessary.
     */
    private void refreshActivitiesIfNeeded() {
        if (shouldRefreshActivities()) {
            refreshActivities();
        }
    }

    /**
     * Check if member profiles cache should be refreshed.
     */
    private boolean shouldRefreshMemberProfiles() {
        return memberProfilesLastRefresh == null ||
               ChronoUnit.MINUTES.between(memberProfilesLastRefresh, LocalDateTime.now()) >= refreshIntervalMinutes ||
               memberProfilesCache.isEmpty();
    }

    /**
     * Check if activities cache should be refreshed.
     */
    private boolean shouldRefreshActivities() {
        return activitiesLastRefresh == null ||
               ChronoUnit.MINUTES.between(activitiesLastRefresh, LocalDateTime.now()) >= refreshIntervalMinutes ||
               activitiesCache.isEmpty();
    }

    /**
     * Get cache statistics for monitoring.
     */
    public CacheStats getCacheStats() {
        return new CacheStats(
                memberProfilesCache.size(),
                activitiesCache.size(),
                memberProfilesLastRefresh,
                activitiesLastRefresh
        );
    }

    /**
     * Cache statistics holder.
     */
    public static class CacheStats {
        private final int memberProfilesCount;
        private final int activitiesCount;
        private final LocalDateTime memberProfilesLastRefresh;
        private final LocalDateTime activitiesLastRefresh;

        public CacheStats(int memberProfilesCount, int activitiesCount, 
                         LocalDateTime memberProfilesLastRefresh, LocalDateTime activitiesLastRefresh) {
            this.memberProfilesCount = memberProfilesCount;
            this.activitiesCount = activitiesCount;
            this.memberProfilesLastRefresh = memberProfilesLastRefresh;
            this.activitiesLastRefresh = activitiesLastRefresh;
        }

        public int getMemberProfilesCount() { return memberProfilesCount; }
        public int getActivitiesCount() { return activitiesCount; }
        public LocalDateTime getMemberProfilesLastRefresh() { return memberProfilesLastRefresh; }
        public LocalDateTime getActivitiesLastRefresh() { return activitiesLastRefresh; }
    }
}