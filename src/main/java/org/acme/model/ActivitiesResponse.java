package org.acme.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Wrapper class for the response from the Activities API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ActivitiesResponse {
    
    @JsonProperty("content")
    private List<Activity> content;
    
    // Getters and setters
    
    public List<Activity> getContent() {
        return content;
    }
    
    public void setContent(List<Activity> content) {
        this.content = content;
    }
    
    /**
     * Get the total number of activities in the response.
     * 
     * @return The number of activities
     */
    public int getCount() {
        return content != null ? content.size() : 0;
    }
}