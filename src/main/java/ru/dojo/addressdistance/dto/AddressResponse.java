package ru.dojo.addressdistance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddressResponse {
    private String address;
    private Coordinate yandex;
    private Coordinate dadata;
    private Double distanceMeters;
    private String comparisonResult;
    private Long recordId;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Coordinate {
        private Double lat;
        private Double lon;
    }
}
