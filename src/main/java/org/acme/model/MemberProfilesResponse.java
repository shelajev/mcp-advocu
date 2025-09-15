package org.acme.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Wrapper class for the response from the Members API.
 */
public class MemberProfilesResponse {
    
    @JsonProperty("content")
    private List<MemberProfile> content;
    
    // Getters and setters
    
    public List<MemberProfile> getContent() {
        return content;
    }
    
    public void setContent(List<MemberProfile> content) {
        this.content = content;
    }
    
    /**
     * Get the total number of members in the response.
     * 
     * @return The number of members
     */
    public int getCount() {
        return content != null ? content.size() : 0;
    }
}