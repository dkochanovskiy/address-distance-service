package ru.dojo.addressdistance.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;
import ru.dojo.addressdistance.dto.AddressRequest;
import ru.dojo.addressdistance.dto.AddressResponse;
import ru.dojo.addressdistance.dto.DadataResponse;
import ru.dojo.addressdistance.dto.YandexResponse;
import ru.dojo.addressdistance.entity.AddressRecord;
import ru.dojo.addressdistance.exception.GeocodeException;
import ru.dojo.addressdistance.repository.AddressRecordRepository;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AddressService {

    private final YandexGeocodeService yandexService;
    private final DadataGeocodeService dadataService;
    private final AddressRecordRepository repository;
    private final ObjectMapper objectMapper;

    @Value("${api.mock.enabled:false}")
    private boolean mockEnabled;

    @Transactional
    public Mono<AddressResponse> processAddress(AddressRequest request) {
        String address = request.getAddress();
        log.info("Processing address: {}", address);

        Optional<AddressRecord> cached = repository.findByAddress(address);
        if (cached.isPresent()) {
            log.info("Found cached result for address: {}", address);
            return Mono.just(mapToResponse(cached.get()));
        }

        return callExternalApis(address);
    }

    private Mono<AddressResponse> callExternalApis(String address) {
        log.info("Calling external APIs for address: {}", address);

        return Mono.zip(
                        yandexService.getCoordinates(address)
                                .doOnSuccess(r -> log.info("Yandex service returned success")),
                        dadataService.getCoordinates(address)
                                .doOnSuccess(r -> log.info("Dadata service returned success"))
                )
                .flatMap(tuple -> {
                    YandexResponse yandexResponse = tuple.getT1();
                    DadataResponse dadataResponse = tuple.getT2();

                    log.info("Extracting coordinates from responses");

                    Double[] yandexCoords = yandexService.extractCoordinates(yandexResponse);
                    Double[] dadataCoords = dadataService.extractCoordinates(dadataResponse);

                    log.info("Yandex coords: lat={}, lon={}", yandexCoords[0], yandexCoords[1]);
                    log.info("Dadata coords: lat={}, lon={}", dadataCoords[0], dadataCoords[1]);

                    double distance = calculateDistance(
                            yandexCoords[0], yandexCoords[1],
                            dadataCoords[0], dadataCoords[1]
                    );

                    AddressRecord record = buildRecord(
                            address,
                            yandexCoords, dadataCoords,
                            distance,
                            yandexResponse, dadataResponse
                    );

                    AddressRecord saved = repository.save(record);
                    log.info("Saved record with id: {}", saved.getId());

                    return Mono.just(mapToResponse(saved));
                })
                .onErrorResume(e -> {
                    log.error("Error processing address: {}", e.getMessage(), e);
                    return Mono.error(new GeocodeException("Failed to process address: " + e.getMessage()));
                });
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371000;
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);

        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c;
    }

    private AddressRecord buildRecord(String address, Double[] yandex, Double[] dadata,
                                      double distance, YandexResponse yandexResp, DadataResponse dadataResp) {
        try {
            AddressRecord record = new AddressRecord();
            record.setAddress(address);
            record.setYandexLat(yandex[0]);
            record.setYandexLon(yandex[1]);
            record.setDadataLat(dadata[0]);
            record.setDadataLon(dadata[1]);
            record.setDistanceMeters(distance);
            record.setRawYandexResponse(objectMapper.writeValueAsString(yandexResp));
            record.setRawDadataResponse(objectMapper.writeValueAsString(dadataResp));
            return record;
        } catch (Exception e) {
            throw new RuntimeException("Failed to serialize responses", e);
        }
    }

    private AddressResponse mapToResponse(AddressRecord record) {
        String comparison = calculateComparison(
                record.getYandexLat(), record.getYandexLon(),
                record.getDadataLat(), record.getDadataLon(),
                record.getDistanceMeters()
        );

        AddressResponse response = new AddressResponse();
        response.setAddress(record.getAddress());

        AddressResponse.Coordinate yandexCoord = new AddressResponse.Coordinate();
        yandexCoord.setLat(record.getYandexLat());
        yandexCoord.setLon(record.getYandexLon());
        response.setYandex(yandexCoord);

        AddressResponse.Coordinate dadataCoord = new AddressResponse.Coordinate();
        dadataCoord.setLat(record.getDadataLat());
        dadataCoord.setLon(record.getDadataLon());
        response.setDadata(dadataCoord);

        response.setDistanceMeters(record.getDistanceMeters());
        response.setComparisonResult(comparison);
        response.setRecordId(record.getId());

        return response;
    }

    private String calculateComparison(Double lat1, Double lon1, Double lat2, Double lon2, Double distance) {
        if (distance < 100) {
            return "✅ Отличное совпадение! Расхождение менее 100 метров";
        } else if (distance < 500) {
            return "⚠️ Приемлемое расхождение: " + String.format("%.0f", distance) + " метров";
        } else {
            return "❌ Большое расхождение: " + String.format("%.0f", distance) + " метров. Рекомендуется проверить адрес";
        }
    }
}