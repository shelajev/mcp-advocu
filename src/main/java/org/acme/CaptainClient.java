package org.acme;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.acme.model.MemberProfile;

import io.quarkiverse.mcp.server.TextContent;
import io.quarkiverse.mcp.server.Tool;
import io.quarkiverse.mcp.server.ToolArg;
import io.quarkiverse.mcp.server.ToolResponse;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;

@Singleton
public class CaptainClient {

    @Inject
    CacheService cacheService;

    public CaptainClient() {
    }

    public List<MemberProfile> getAllCaptainsProfiles() {
        // Get all member profiles from cache and filter out offboarded members
        return cacheService.getMemberProfiles().stream()
                .filter(member -> member.getOffboardDate() == null)
                .collect(Collectors.toList());
    }

    @Tool(description = "Filter captains by country")
    public ToolResponse filterCaptainsByCountry(@ToolArg(description = "The country to filter by: ") String country) {
        List<MemberProfile> allCaptains = getAllCaptainsProfiles();

        List<MemberProfile> filteredMembers = allCaptains.stream()
                .filter(member -> country.trim().equalsIgnoreCase(member.getCountry()))
                .collect(Collectors.toList());

        if (filteredMembers.isEmpty()) {
            return ToolResponse.success(
                    new TextContent("No captains found in " + country + "."));
        }

        StringBuilder result = new StringBuilder();
        result.append("Found ").append(filteredMembers.size()).append(" captains in ").append(country).append(":\n\n");

        for (MemberProfile member : filteredMembers) {
            result.append(formatCaptainInfo(member)).append("\n");
        }

        return ToolResponse.success(new TextContent(result.toString()));
    }

    @Tool(description = "Search the captains")
    public ToolResponse searchCaptains(@ToolArg(description = "Search query for captain name, email, or id; search in the tags, and custom properties.") String query) {
        List<MemberProfile> allCaptains = getAllCaptainsProfiles();

        List<MemberProfile> filteredMembers = allCaptains.stream()
                .filter(member -> {
                    String fullName = (member.getFirstName() + " " + member.getLastName()).trim();
                    
                    // Search in basic fields
                    if (member.getEmail().toLowerCase().contains(query.toLowerCase()) ||
                        fullName.toLowerCase().contains(query.toLowerCase()) ||
                        (member.getFirstName() != null && member.getFirstName().toLowerCase().contains(query.toLowerCase())) ||
                        (member.getLastName() != null && member.getLastName().toLowerCase().contains(query.toLowerCase()))) {
                        return true;
                    }
                    
                    // Search in tags
                    if (member.getTags() != null) {
                        for (String tag : member.getTags()) {
                            if (tag.toLowerCase().contains(query.toLowerCase())) {
                                return true;
                            }
                        }
                    }
                    
                    // Search in custom properties
                    if (member.getCustomProperties() != null) {
                        for (Object value : member.getCustomProperties().values()) {
                            if (value != null && value.toString().toLowerCase().contains(query.toLowerCase())) {
                                return true;
                            }
                        }
                    }
                    
                    return false;
                })
                .collect(Collectors.toList());

        if (filteredMembers.isEmpty()) {
            return ToolResponse.success(
                    new TextContent("No captains found matching query '" + query + "'."));
        }

        StringBuilder result = new StringBuilder();
        result.append("Found ").append(filteredMembers.size()).append(" captains matching '").append(query).append("':\n\n");

        for (MemberProfile member : filteredMembers) {
            result.append(formatCaptainInfo(member)).append("\n");
        }

        return ToolResponse.success(new TextContent(result.toString()));
    }

    /**
     * Format comprehensive captain information for LLM consumption.
     * 
     * @param member The member profile to format
     * @return Formatted string with all captain information
     */
    private String formatCaptainInfo(MemberProfile member) {
        StringBuilder sb = new StringBuilder();
        
        // Basic Information
        sb.append("=== Captain Profile ===\n");
        sb.append("Name: ").append(member.getFirstName() != null ? member.getFirstName() : "").append(" ")
          .append(member.getLastName() != null ? member.getLastName() : "").append("\n");
        sb.append("Email: ").append(member.getEmail() != null ? member.getEmail() : "N/A").append("\n");
        sb.append("User ID: ").append(member.getUserId() != null ? member.getUserId() : "N/A").append("\n");
        sb.append("Country: ").append(member.getCountry() != null ? member.getCountry() : "N/A").append("\n");
        
        // Professional Information
        if (member.getJobTitle() != null) {
            sb.append("Job Title: ").append(member.getJobTitle()).append("\n");
        }
        
        if (member.getPronouns() != null) {
            sb.append("Pronouns: ").append(member.getPronouns()).append("\n");
        }
        
        // Membership Information
        sb.append("Member Since: ").append(member.getMemberSince() != null ? member.getMemberSince() : "N/A").append("\n");
        if (member.getOffboardDate() != null) {
            sb.append("Offboard Date: ").append(member.getOffboardDate()).append("\n");
        }
        
        // Biography
        if (member.getBioPlainText() != null && !member.getBioPlainText().trim().isEmpty()) {
            sb.append("Biography: ").append(member.getBioPlainText()).append("\n");
        }
        
        // Technical Information
        if (member.getProgrammingLanguages() != null && !member.getProgrammingLanguages().isEmpty()) {
            sb.append("Programming Languages: ").append(String.join(", ", member.getProgrammingLanguages())).append("\n");
        }
        
        if (member.getPreferredActivities() != null && !member.getPreferredActivities().isEmpty()) {
            sb.append("Preferred Activities: ").append(String.join(", ", member.getPreferredActivities())).append("\n");
        }
        
        if (member.getPassionateWithTopics() != null && !member.getPassionateWithTopics().isEmpty()) {
            sb.append("Passionate About: ").append(String.join(", ", member.getPassionateWithTopics())).append("\n");
        }
        
        // Tags
        if (member.getTags() != null && !member.getTags().isEmpty()) {
            sb.append("Tags: ").append(String.join(", ", member.getTags())).append("\n");
        }
        
        // Social Links
        if (member.getSocials() != null && !member.getSocials().isEmpty()) {
            sb.append("Social Links:\n");
            member.getSocials().forEach((platform, url) -> 
                sb.append("  - ").append(platform).append(": ").append(url).append("\n"));
        }
        
        // Custom Properties
        if (member.getCustomProperties() != null && !member.getCustomProperties().isEmpty()) {
            sb.append("Additional Properties:\n");
            member.getCustomProperties().forEach((key, value) -> 
                sb.append("  - ").append(key).append(": ").append(value).append("\n"));
        }
        
        return sb.toString();
    }
}