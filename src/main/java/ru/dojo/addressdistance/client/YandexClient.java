package ru.dojo.addressdistance.client;

import ru.dojo.addressdistance.dto.YandexResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
@Slf4j
public class YandexClient {

    private final WebClient yandexWebClient;

    @Value("${api.yandex.api-key}")
    private String apiKey;

    public Mono<YandexResponse> geocode(String address) {
        log.info("Calling Yandex API for address: {}", address);

        String encodedAddress = URLEncoder.encode(address, StandardCharsets.UTF_8);
        log.debug("Encoded address: {}", encodedAddress);

        String fullUrl = "https://geocode-maps.yandex.ru/1.x/?apikey=" + apiKey +
                "&format=json&geocode=" + encodedAddress + "&results=1";
        log.info("🔍 FULL YANDEX URL: {}", fullUrl);

        return yandexWebClient.get()
                .uri(fullUrl)
                .retrieve()
                .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                        response -> response.bodyToMono(String.class)
                                .flatMap(error -> {
                                    log.error("Yandex API error response: {}", error);
                                    return Mono.error(new RuntimeException("Yandex API error: " + error));
                                }))
                .bodyToMono(YandexResponse.class)
                .doOnSuccess(response -> {
                    log.debug("Yandex API response received");
                    if (response != null && response.getResponse() != null &&
                            response.getResponse().getGeoObjectCollection() != null &&
                            response.getResponse().getGeoObjectCollection().getFeatureMember() != null) {
                        int size = response.getResponse().getGeoObjectCollection().getFeatureMember().size();
                        log.info("✅ Yandex found {} results", size);
                    } else {
                        log.warn("Yandex response structure is empty");
                    }
                })
                .doOnError(error -> log.error("Yandex API error: {}", error.getMessage()));
    }
}