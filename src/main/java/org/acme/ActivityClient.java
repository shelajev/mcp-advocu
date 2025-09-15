package org.acme;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import java.time.LocalDate;

import org.acme.model.Activity;

import io.quarkiverse.mcp.server.TextContent;
import io.quarkiverse.mcp.server.Tool;
import io.quarkiverse.mcp.server.ToolArg;
import io.quarkiverse.mcp.server.ToolResponse;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

@Singleton
public class ActivityClient {

    @Inject
    CacheService cacheService;

    public ActivityClient() {
    }

    private List<Activity> fetchAllActivities() {
        // Get all activities from cache
        return cacheService.getActivities();
    }

    private ToolResponse getActivitiesSince(String sinceDate) {
        try {
            List<Activity> allActivities = fetchAllActivities();

            List<Activity> filteredActivities = allActivities.stream()
                    .filter(activity -> activity.getSubmissionDate().compareTo(sinceDate) >= 0)
                    .collect(Collectors.toList());

            if (filteredActivities.isEmpty()) {
                return ToolResponse.success(
                        new TextContent("No activities found since " + sinceDate + "."));
            }

            StringBuilder result = new StringBuilder();
            result.append("Found ").append(filteredActivities.size()).append(" activities since ").append(sinceDate).append(":\n\n");

            for (Activity activity : filteredActivities) {
                result.append(formatActivity(activity));
            }

            return ToolResponse.success(new TextContent(result.toString()));
        } catch (Exception e) {
            return ToolResponse.error("Error fetching activities: " + e.getMessage());
        }
    }

    @Tool(description = "Filter activities by keyword in title or description")
    public ToolResponse filterActivitiesByKeyword(@ToolArg(description = "The keyword to search for in title or description") String keyword,
                                                  @ToolArg(description = "The start date for the search window (YYYY-MM-DD) default is 1 week ago.", required = false) String since,
                                                  @ToolArg(description = "The end date for the search window (YYYY-MM-DD) default is now.", required = false) String until) {
        try {
            String sinceToUse = since;
            if (sinceToUse == null) {
                sinceToUse = LocalDate.now().minusWeeks(1).format(DateTimeFormatter.ISO_LOCAL_DATE);
            }
            String untilToUse = until;
            if (untilToUse == null) {
                untilToUse = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
            }
            List<Activity> allActivities = fetchAllActivities();
            
            final String finalSince = sinceToUse;
            final String finalUntil = untilToUse;

            List<Activity> filteredActivities = allActivities.stream()
                    .filter(activity -> {
                        String title = activity.getData() != null ? activity.getData().getTitle() : "";
                        String description = activity.getData() != null ? activity.getData().getDescription() : "";
                        
                        return (title != null && title.toLowerCase().contains(keyword.toLowerCase())) ||
                               (description != null && description.toLowerCase().contains(keyword.toLowerCase()));
                    })
                    .filter(activity -> {
                        LocalDate submissionDate = LocalDate.parse(activity.getSubmissionDate().substring(0, 10));
                        LocalDate sinceDate = LocalDate.parse(finalSince);
                        return !submissionDate.isBefore(sinceDate);
                    })
                    .filter(activity -> {
                        LocalDate submissionDate = LocalDate.parse(activity.getSubmissionDate().substring(0, 10));
                        LocalDate untilDate = LocalDate.parse(finalUntil);
                        return !submissionDate.isAfter(untilDate);
                    })
                    .collect(Collectors.toList());
            
            if (filteredActivities.isEmpty()) {
                return ToolResponse.success(
                        new TextContent("No activities found with keyword '" + keyword + "'."));
            }
            
            StringBuilder result = new StringBuilder();
            result.append("Found ").append(filteredActivities.size()).append(" activities with keyword '" + keyword + "':\n\n");
            
            for (Activity activity : filteredActivities) {
                result.append(formatActivity(activity));
            }
            
            return ToolResponse.success(new TextContent(result.toString()));
        } catch (Exception e) {
            return ToolResponse.error("Error filtering activities by keyword: " + e.getMessage());
        }
    }

    @Tool(description = "Get all activities submitted by a specific captain")
    public ToolResponse getActivitiesByCaptainId(@ToolArg(description = "Captain identifier (email, name, or user ID)") String captainId,
                                                 @ToolArg(description = "The start date for the search window (YYYY-MM-DD), default is 1 week ago", required = false) String since,
                                                 @ToolArg(description = "The end date for the search window (YYYY-MM-DD), default is now", required = false) String until) {
        try {
            String sinceToUse = since;
            if (sinceToUse == null) {
                sinceToUse = LocalDate.now().minusWeeks(1).format(DateTimeFormatter.ISO_LOCAL_DATE);
            }
            String untilToUse = until;
            if (untilToUse == null) {
                untilToUse = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE);
            }
            List<Activity> allActivities = fetchAllActivities();
            
            final String finalSince = sinceToUse;
            final String finalUntil = untilToUse;

            List<Activity> filteredActivities = allActivities.stream()
                    .filter(activity -> {
                        Activity.Reporter reporter = activity.getReporter();
                        if (reporter == null) return false;
                        
                        String fullName = (reporter.getFirstName() + " " + reporter.getLastName()).trim();
                        return reporter.getEmail().equalsIgnoreCase(captainId) ||
                               (reporter.getUserId() != null && reporter.getUserId().equalsIgnoreCase(captainId)) ||
                               fullName.toLowerCase().contains(captainId.toLowerCase()) ||
                               (reporter.getFirstName() != null && reporter.getFirstName().toLowerCase().contains(captainId.toLowerCase())) ||
                               (reporter.getLastName() != null && reporter.getLastName().toLowerCase().contains(captainId.toLowerCase()));
                    })
                    .filter(activity -> {
                        LocalDate submissionDate = LocalDate.parse(activity.getSubmissionDate().substring(0, 10));
                        LocalDate sinceDate = LocalDate.parse(finalSince);
                        return !submissionDate.isBefore(sinceDate);
                    })
                    .filter(activity -> {
                        LocalDate submissionDate = LocalDate.parse(activity.getSubmissionDate().substring(0, 10));
                        LocalDate untilDate = LocalDate.parse(finalUntil);
                        return !submissionDate.isAfter(untilDate);
                    })
                    .collect(Collectors.toList());
            
            if (filteredActivities.isEmpty()) {
                return ToolResponse.success(
                        new TextContent("No activities found for captain '" + captainId + "'."));
            }
            
            StringBuilder result = new StringBuilder();
            result.append("Found ").append(filteredActivities.size()).append(" activities for captain '" + captainId + "':\n\n");
            
            for (Activity activity : filteredActivities) {
                result.append(formatActivity(activity));
            }
            
            return ToolResponse.success(new TextContent(result.toString()));
        } catch (Exception e) {
            return ToolResponse.error("Error fetching activities by captain: " + e.getMessage());
        }
    }

    @Tool(description = "Get recent activities within a specified number of days")
    public ToolResponse getRecentActivities(@ToolArg(description = "Number of days back to search (e.g., 7 for last week)") int days) {
        try {
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(days);
            String cutoffDateStr = cutoffDate.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) + "Z";
            
            return getActivitiesSince(cutoffDateStr);
        } catch (Exception e) {
            return ToolResponse.error("Error fetching recent activities: " + e.getMessage());
        }
    }

    private String formatActivity(Activity activity) {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Activity ===\n");
        sb.append("Title: ").append(activity.getData() != null ? activity.getData().getTitle() : "N/A").append("\n");
        sb.append("Activity ID: ").append(activity.getActivityId()).append("\n");
        sb.append("Type: ").append(activity.getType()).append("\n");
        sb.append("Submission Date: ").append(activity.getSubmissionDate()).append("\n");
        sb.append("Updated Date: ").append(activity.getUpdatedDate()).append("\n");
        
        // CRITICAL: Ensure activity URL is always present and prominent
        String activityUrl = getActivityUrl(activity);
        if (activityUrl != null) {
            sb.append("URL: ").append(activityUrl).append("\n");
        } else {
            sb.append("URL: NOT AVAILABLE\n");
        }
        
        if (activity.getReporter() != null) {
            String reporterName = (activity.getReporter().getFirstName() + " " + activity.getReporter().getLastName()).trim();
            sb.append("Reporter: ").append(reporterName);
            if (activity.getReporter().getEmail() != null) {
                sb.append(" (").append(activity.getReporter().getEmail()).append(")");
            }
            sb.append("\n");
        }
        
        if (activity.getData() != null && activity.getData().getDescription() != null) {
            sb.append("Description: ").append(activity.getData().getDescription()).append("\n");
        }
        
        // Include metrics if available
        if (activity.getData() != null && activity.getData().getMetrics() != null && !activity.getData().getMetrics().isEmpty()) {
            sb.append("Metrics: ");
            activity.getData().getMetrics().forEach((key, value) -> 
                sb.append(key).append("=").append(value).append(" "));
            sb.append("\n");
        }
        
        // Include additional activity-specific information
        if (activity.getData() != null && activity.getData().getCustomProperties() != null) {
            activity.getData().getCustomProperties().forEach((key, value) -> {
                // Skip URL fields since we handled them above
                if (!key.toLowerCase().contains("url") && !key.equals("link")) {
                    sb.append(key).append(": ").append(value).append("\n");
                }
            });
        }
        
        sb.append("\n");
        return sb.toString();
    }
    
    /**
     * Extract the activity URL from various possible locations in the activity data.
     * This ensures the URL is always available for LLM consumption.
     */
    private String getActivityUrl(Activity activity) {
        if (activity.getData() == null) {
            return null;
        }
        
        // Check common URL field names in custom properties
        if (activity.getData().getCustomProperties() != null) {
            Object activityUrl = activity.getData().getCustomProperties().get("activityUrl");
            if (activityUrl != null) {
                return activityUrl.toString();
            }
            
            Object link = activity.getData().getCustomProperties().get("link");
            if (link != null) {
                return link.toString();
            }
            
            Object url = activity.getData().getCustomProperties().get("url");
            if (url != null) {
                return url.toString();
            }
        }
        
        // For activities that might have URL in other locations
        // This would need to be extended based on activity types we discover
        return null;
    }
}