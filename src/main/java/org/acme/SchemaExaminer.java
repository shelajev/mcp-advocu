package org.acme;

import java.util.List;

import org.acme.model.Activity;
import org.acme.model.MemberProfile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;

/**
 * Utility class to examine the JSON schema of cached Advocu API data.
 */
@Singleton
public class SchemaExaminer {

    @Inject
    CacheService cacheService;

    private final ObjectMapper objectMapper;

    public SchemaExaminer() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    /**
     * Examine the JSON schema for cached member profiles.
     */
    public void examineMemberProfilesSchema() {
        try {
            System.out.println("=== EXAMINING CACHED MEMBER PROFILES SCHEMA ===");
            
            List<MemberProfile> memberProfiles = cacheService.getMemberProfiles();
            
            System.out.println("\n--- Cached Data Structure Analysis ---");
            System.out.println("Total Member Profiles in Cache: " + memberProfiles.size());
            
            if (!memberProfiles.isEmpty()) {
                System.out.println("\n--- Sample Member Profile (from cache) ---");
                MemberProfile sampleMember = memberProfiles.get(0);
                System.out.println("Sample Member JSON:");
                System.out.println(objectMapper.writeValueAsString(sampleMember));
                
                System.out.println("\n--- Member Profile Fields ---");
                System.out.println("User ID: " + sampleMember.getUserId());
                System.out.println("Email: " + sampleMember.getEmail());
                System.out.println("First Name: " + sampleMember.getFirstName());
                System.out.println("Last Name: " + sampleMember.getLastName());
                System.out.println("Country: " + sampleMember.getCountry());
                System.out.println("Member Since: " + sampleMember.getMemberSince());
                System.out.println("Offboard Date: " + sampleMember.getOffboardDate());
                System.out.println("Tags: " + sampleMember.getTags());
                System.out.println("Socials: " + sampleMember.getSocials());
                System.out.println("Custom Properties: " + sampleMember.getCustomProperties());
            } else {
                System.out.println("No member profiles found in cache. Cache may need to be refreshed.");
            }
            
        } catch (Exception e) {
            System.err.println("Error examining member profiles schema: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Examine the JSON schema for cached activities.
     */
    public void examineActivitiesSchema() {
        try {
            System.out.println("\n=== EXAMINING CACHED ACTIVITIES SCHEMA ===");
            
            List<Activity> activities = cacheService.getActivities();
            
            System.out.println("\n--- Cached Activities Structure Analysis ---");
            System.out.println("Total Activities in Cache: " + activities.size());
            
            if (!activities.isEmpty()) {
                System.out.println("\n--- Sample Activity (from cache) ---");
                Activity sampleActivity = activities.get(0);
                System.out.println("Sample Activity JSON:");
                System.out.println(objectMapper.writeValueAsString(sampleActivity));
                
                System.out.println("\n--- Activity Fields ---");
                System.out.println("Activity ID: " + sampleActivity.getActivityId());
                System.out.println("Type: " + sampleActivity.getType());
                System.out.println("Submission Date: " + sampleActivity.getSubmissionDate());
                System.out.println("Updated Date: " + sampleActivity.getUpdatedDate());
                
                if (sampleActivity.getReporter() != null) {
                    System.out.println("\n--- Reporter Fields ---");
                    System.out.println("Reporter User ID: " + sampleActivity.getReporter().getUserId());
                    System.out.println("Reporter Email: " + sampleActivity.getReporter().getEmail());
                    System.out.println("Reporter First Name: " + sampleActivity.getReporter().getFirstName());
                    System.out.println("Reporter Last Name: " + sampleActivity.getReporter().getLastName());
                }
                
                if (sampleActivity.getData() != null) {
                    System.out.println("\n--- Activity Data Fields ---");
                    System.out.println("Title: " + sampleActivity.getData().getTitle());
                    System.out.println("Description: " + sampleActivity.getData().getDescription());
                    System.out.println("Metrics: " + sampleActivity.getData().getMetrics());
                    System.out.println("Custom Properties: " + sampleActivity.getData().getCustomProperties());
                }
            } else {
                System.out.println("No activities found in cache. Cache may need to be refreshed.");
            }
            
        } catch (Exception e) {
            System.err.println("Error examining activities schema: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Run both schema examinations.
     */
    public void examineAllSchemas() {
        System.out.println("Starting schema examination...");
        examineMemberProfilesSchema();
        examineActivitiesSchema();
        System.out.println("\nSchema examination completed.");
    }
}