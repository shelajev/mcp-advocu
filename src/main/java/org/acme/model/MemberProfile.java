package org.acme.model;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Model class for a member profile from the Advocu API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class MemberProfile {
    
    @JsonProperty("userId")
    private String userId;
    
    @JsonProperty("email")
    private String email;
    
    @JsonProperty("firstName")
    private String firstName;
    
    @JsonProperty("lastName")
    private String lastName;
    
    @JsonProperty("country")
    private String country;
    
    @JsonProperty("memberSince")
    private String memberSince;
    
    @JsonProperty("offboardDate")
    private String offboardDate;
    
    @JsonProperty("tags")
    private List<String> tags;
    
    @JsonProperty("socials")
    private Map<String, String> socials;
    
    @JsonProperty("jobTitle")
    private String jobTitle;
    
    @JsonProperty("bio")
    private String bio;
    
    @JsonProperty("bio_plain_text")
    private String bioPlainText;
    
    @JsonProperty("pronouns")
    private String pronouns;
    
    @JsonProperty("programmingLanguages")
    private List<String> programmingLanguages;
    
    @JsonProperty("preferredActivities")
    private List<String> preferredActivities;
    
    @JsonProperty("passionateWithTopics")
    private List<String> passionateWithTopics;
    
    // This will capture any custom properties not explicitly defined
    private Map<String, Object> customProperties;
    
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
    
    public String getCountry() {
        return country;
    }
    
    public void setCountry(String country) {
        this.country = country;
    }
    
    public String getMemberSince() {
        return memberSince;
    }
    
    public void setMemberSince(String memberSince) {
        this.memberSince = memberSince;
    }
    
    public String getOffboardDate() {
        return offboardDate;
    }
    
    public void setOffboardDate(String offboardDate) {
        this.offboardDate = offboardDate;
    }
    
    public List<String> getTags() {
        return tags;
    }
    
    public void setTags(List<String> tags) {
        this.tags = tags;
    }
    
    public Map<String, String> getSocials() {
        return socials;
    }
    
    public void setSocials(Map<String, String> socials) {
        this.socials = socials;
    }
    
    public Map<String, Object> getCustomProperties() {
        return customProperties;
    }
    
    public void setCustomProperties(Map<String, Object> customProperties) {
        this.customProperties = customProperties;
    }
    
    public String getJobTitle() {
        return jobTitle;
    }
    
    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }
    
    public String getBio() {
        return bio;
    }
    
    public void setBio(String bio) {
        this.bio = bio;
    }
    
    public String getBioPlainText() {
        return bioPlainText;
    }
    
    public void setBioPlainText(String bioPlainText) {
        this.bioPlainText = bioPlainText;
    }
    
    public String getPronouns() {
        return pronouns;
    }
    
    public void setPronouns(String pronouns) {
        this.pronouns = pronouns;
    }
    
    public List<String> getProgrammingLanguages() {
        return programmingLanguages;
    }
    
    public void setProgrammingLanguages(List<String> programmingLanguages) {
        this.programmingLanguages = programmingLanguages;
    }
    
    public List<String> getPreferredActivities() {
        return preferredActivities;
    }
    
    public void setPreferredActivities(List<String> preferredActivities) {
        this.preferredActivities = preferredActivities;
    }
    
    public List<String> getPassionateWithTopics() {
        return passionateWithTopics;
    }
    
    public void setPassionateWithTopics(List<String> passionateWithTopics) {
        this.passionateWithTopics = passionateWithTopics;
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
}