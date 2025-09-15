package org.acme.model;

import java.util.Map;
import java.util.HashMap;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonAnyGetter;
import com.fasterxml.jackson.annotation.JsonAnySetter;

/**
 * Model class for an activity from the Advocu API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Activity {
    
    @JsonProperty("type")
    private String type;
    
    @JsonProperty("reporter")
    private Reporter reporter;
    
    @JsonProperty("data")
    private ActivityData data;
    
    @JsonProperty("submissionDate")
    private String submissionDate;
    
    @JsonProperty("updatedDate")
    private String updatedDate;
    
    @JsonProperty("activityId")
    private String activityId;
    
    // Getters and setters
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public Reporter getReporter() {
        return reporter;
    }
    
    public void setReporter(Reporter reporter) {
        this.reporter = reporter;
    }
    
    public ActivityData getData() {
        return data;
    }
    
    public void setData(ActivityData data) {
        this.data = data;
    }
    
    public String getSubmissionDate() {
        return submissionDate;
    }
    
    public void setSubmissionDate(String submissionDate) {
        this.submissionDate = submissionDate;
    }
    
    public String getUpdatedDate() {
        return updatedDate;
    }
    
    public void setUpdatedDate(String updatedDate) {
        this.updatedDate = updatedDate;
    }
    
    public String getActivityId() {
        return activityId;
    }
    
    public void setActivityId(String activityId) {
        this.activityId = activityId;
    }
    
    /**
     * Reporter information for an activity.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Reporter {
        
        @JsonProperty("userId")
        private String userId;
        
        @JsonProperty("email")
        private String email;
        
        @JsonProperty("firstName")
        private String firstName;
        
        @JsonProperty("lastName")
        private String lastName;
        
        // Getters and setters
        
        public String getUserId() {
            return userId;
        }
        
        public void setUserId(String userId) {
            this.userId = userId;
        }
        
        public String getEmail() {
            return email;
        }
        
        public void setEmail(String email) {
            this.email = email;
        }
        
        public String getFirstName() {
            return firstName;
        }
        
        public void setFirstName(String firstName) {
            this.firstName = firstName;
        }
        
        public String getLastName() {
            return lastName;
        }
        
        public void setLastName(String lastName) {
            this.lastName = lastName;
        }
    }
    
    /**
     * Activity data containing title, description, metrics, and custom properties.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ActivityData {
        
        @JsonProperty("title")
        private String title;
        
        @JsonProperty("description")
        private String description;
        
        @JsonProperty("metrics")
        private Map<String, Number> metrics;
        
        // This will capture any custom properties not explicitly defined
        private Map<String, Object> customProperties = new HashMap<>();
        
        // Getters and setters
        
        public String getTitle() {
            return title;
        }
        
        public void setTitle(String title) {
            this.title = title;
        }
        
        public String getDescription() {
            return description;
        }
        
        public void setDescription(String description) {
            this.description = description;
        }
        
        public Map<String, Number> getMetrics() {
            return metrics;
        }
        
        public void setMetrics(Map<String, Number> metrics) {
            this.metrics = metrics;
        }
        
        public Map<String, Object> getCustomProperties() {
            return customProperties;
        }
        
        public void setCustomProperties(Map<String, Object> customProperties) {
            this.customProperties = customProperties;
        }
        
        /**
         * Get a custom property value by name.
         * 
         * @param propertyName The name of the custom property
         * @return The value of the custom property, or null if not found
         */
        public Object getCustomProperty(String propertyName) {
            return customProperties != null ? customProperties.get(propertyName) : null;
        }
        
        @JsonAnyGetter
        public Map<String, Object> getAnyProperties() {
            return customProperties;
        }
        
        @JsonAnySetter
        public void setAnyProperty(String name, Object value) {
            if (customProperties == null) {
                customProperties = new HashMap<>();
            }
            customProperties.put(name, value);
        }
    }
}