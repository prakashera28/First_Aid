package com.lifeguard.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserProfile {

    private String uid;
    private String displayName;
    private String email;
    private String mobile;
    private String emergencyContact;
    private String bloodGroup;
    private String healthIssues;
    private String language;
}
