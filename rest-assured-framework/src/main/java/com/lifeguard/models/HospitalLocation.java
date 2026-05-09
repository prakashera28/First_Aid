package com.lifeguard.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class HospitalLocation {

    private String name;
    private String address;
    private Double rating;
    private Integer userRatingCount;
    private GeoLocation location;
    private Boolean openNow;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GeoLocation {
        private double latitude;
        private double longitude;
    }
}
