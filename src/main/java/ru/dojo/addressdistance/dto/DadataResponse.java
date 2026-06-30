package ru.dojo.addressdistance.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DadataResponse {

    @JsonProperty("suggestions")
    private List<Suggestion> suggestions;

    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Suggestion {
        @JsonProperty("value")
        private String value;

        @JsonProperty("unrestricted_value")
        private String unrestrictedValue;

        @JsonProperty("data")
        private Data data;
    }

    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Data {
        @JsonProperty("lat")
        private Double lat;

        @JsonProperty("lon")
        private Double lon;

        @JsonProperty("geo_lat")
        private Double geoLat;

        @JsonProperty("geo_lon")
        private Double geoLon;

        @JsonProperty("country")
        private String country;

        @JsonProperty("city")
        private String city;

        @JsonProperty("street")
        private String street;

        @JsonProperty("house")
        private String house;
    }
}