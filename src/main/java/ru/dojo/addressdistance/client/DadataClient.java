package ru.dojo.addressdistance.client;

import ru.dojo.addressdistance.dto.DadataResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class DadataClient {

    private final WebClient dadataWebClient;

    @Value("${api.dadata.api-key}")
    private String apiKey;

    @Value("${api.dadata.secret}")
    private String secret;

    @Value("${api.mock.enabled:true}")
    private boolean mockEnabled;

    public Mono<DadataResponse> geocode(String address) {
        if (mockEnabled) {
            log.info("🔧 Using MOCK Dadata for address: {}", address);
            return Mono.just(createMockResponse(address));
        }

        log.info("Calling Dadata API for address: {}", address);

        String requestBody = String.format("{\"query\": \"%s\", \"count\": 1}", address);
        log.debug("Request body: {}", requestBody);

        return dadataWebClient.post()
                .uri("/geolocate/address")
                .header("Authorization", "Token " + apiKey)
                .header("X-Secret", secret)
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("Accept", "application/json")
                .bodyValue(requestBody)
                .retrieve()
                .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                        response -> response.bodyToMono(String.class)
                                .flatMap(error -> {
                                    log.error("Dadata API error response: {}", error);
                                    return Mono.error(new RuntimeException("Dadata API error: " + error));
                                }))
                .bodyToMono(DadataResponse.class)
                .doOnSuccess(response -> {
                    log.debug("Dadata API response received");
                    if (response != null && response.getSuggestions() != null) {
                        log.info("Dadata found {} suggestions", response.getSuggestions().size());
                    }
                })
                .doOnError(error -> log.error("Dadata API error: {}", error.getMessage()));
    }

    private DadataResponse createMockResponse(String address) {
        DadataResponse response = new DadataResponse();
        DadataResponse.Suggestion suggestion = new DadataResponse.Suggestion();
        DadataResponse.Data data = new DadataResponse.Data();

        data.setLat(55.755864);
        data.setLon(37.617698);
        data.setGeoLat(55.755864);
        data.setGeoLon(37.617698);

        suggestion.setData(data);
        suggestion.setValue(address);
        suggestion.setUnrestrictedValue(address);

        response.setSuggestions(java.util.Collections.singletonList(suggestion));
        return response;
    }
}