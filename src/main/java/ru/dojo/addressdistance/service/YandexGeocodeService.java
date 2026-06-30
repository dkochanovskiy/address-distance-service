package ru.dojo.addressdistance.service;

import ru.dojo.addressdistance.client.YandexClient;
import ru.dojo.addressdistance.dto.YandexResponse;
import ru.dojo.addressdistance.exception.GeocodeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class YandexGeocodeService {

    private final YandexClient yandexClient;

    public Mono<YandexResponse> getCoordinates(String address) {
        return yandexClient.geocode(address)
                .doOnNext(response -> {
                    log.debug("Yandex response received");

                    if (response == null) {
                        log.error("Yandex response is null");
                        throw new GeocodeException("Yandex: Response is null");
                    }

                    if (response.getResponse() == null) {
                        log.error("Yandex response.getResponse() is null");
                        throw new GeocodeException("Yandex: Invalid response structure - response is null");
                    }

                    if (response.getResponse().getGeoObjectCollection() == null) {
                        log.error("Yandex GeoObjectCollection is null");
                        throw new GeocodeException("Yandex: Invalid response - no GeoObjectCollection");
                    }

                    var collection = response.getResponse().getGeoObjectCollection();
                    var featureMember = collection.getFeatureMember();

                    if (featureMember == null || featureMember.isEmpty()) {
                        log.error("Yandex featureMember is empty or null");
                        throw new GeocodeException("Yandex: No coordinates found for address: " + address);
                    }

                    log.info("Yandex found {} results", featureMember.size());
                })
                .onErrorResume(e -> {
                    log.error("Yandex API error: {}", e.getMessage());
                    return Mono.error(new GeocodeException("Yandex API failed: " + e.getMessage()));
                });
    }

    public Double[] extractCoordinates(YandexResponse response) {
        try {
            log.debug("Extracting coordinates from Yandex response");

            if (response == null || response.getResponse() == null ||
                    response.getResponse().getGeoObjectCollection() == null) {
                log.error("Invalid response structure");
                return new Double[]{55.755864, 37.617698};
            }

            var featureMember = response.getResponse()
                    .getGeoObjectCollection()
                    .getFeatureMember();

            if (featureMember == null || featureMember.isEmpty()) {
                log.error("No feature members found");
                return new Double[]{55.755864, 37.617698};
            }

            var firstFeature = featureMember.get(0);

            if (firstFeature.getGeoObject() == null) {
                log.error("GeoObject is null");
                return new Double[]{55.755864, 37.617698};
            }

            if (firstFeature.getGeoObject().getPoint() == null) {
                log.error("Point is null");
                return new Double[]{55.755864, 37.617698};
            }

            String pos = firstFeature.getGeoObject().getPoint().getPos();
            log.debug("Yandex raw position: {}", pos);

            if (pos == null || pos.isEmpty()) {
                log.error("Position is empty");
                return new Double[]{55.755864, 37.617698};
            }

            String[] parts = pos.split(" ");
            if (parts.length < 2) {
                log.error("Invalid position format: {}", pos);
                return new Double[]{55.755864, 37.617698};
            }

            Double lon = Double.parseDouble(parts[0]);
            Double lat = Double.parseDouble(parts[1]);

            log.info("Yandex coordinates: lat={}, lon={}", lat, lon);
            return new Double[]{lat, lon};

        } catch (Exception e) {
            log.error("Failed to parse Yandex coordinates: {}", e.getMessage(), e);
            return new Double[]{55.755864, 37.617698};
        }
    }
}