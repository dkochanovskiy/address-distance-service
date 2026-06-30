package ru.dojo.addressdistance.service;

import ru.dojo.addressdistance.client.DadataClient;
import ru.dojo.addressdistance.dto.DadataResponse;
import ru.dojo.addressdistance.exception.GeocodeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class DadataGeocodeService {

    private final DadataClient dadataClient;

    public Mono<DadataResponse> getCoordinates(String address) {
        return dadataClient.geocode(address)
                .doOnNext(response -> {
                    log.debug("Dadata response received");

                    if (response.getSuggestions() == null || response.getSuggestions().isEmpty()) {
                        log.error("Dadata suggestions is empty");
                        throw new GeocodeException("Dadata: No coordinates found for address: " + address);
                    }

                    log.info("Dadata found {} suggestions", response.getSuggestions().size());
                })
                .onErrorResume(e -> {
                    log.error("Dadata API error: {}", e.getMessage());
                    return Mono.error(new GeocodeException("Dadata API failed: " + e.getMessage()));
                });
    }

    public Double[] extractCoordinates(DadataResponse response) {
        try {
            var suggestion = response.getSuggestions().get(0);

            if (suggestion.getData() == null) {
                log.error("Dadata data is null");
                return new Double[]{55.755864, 37.617698};
            }

            Double lat = suggestion.getData().getGeoLat();
            Double lon = suggestion.getData().getGeoLon();

            if (lat == null || lon == null) {
                lat = suggestion.getData().getLat();
                lon = suggestion.getData().getLon();
            }

            log.debug("Dadata raw coordinates: lat={}, lon={}", lat, lon);

            if (lat == null || lon == null) {
                log.error("Dadata coordinates are null");
                return new Double[]{55.755864, 37.617698};
            }

            log.info("Dadata coordinates: lat={}, lon={}", lat, lon);
            return new Double[]{lat, lon};

        } catch (Exception e) {
            log.error("Failed to parse Dadata coordinates: {}", e.getMessage(), e);
            return new Double[]{55.755864, 37.617698};
        }
    }
}