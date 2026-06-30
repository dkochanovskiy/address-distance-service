package ru.dojo.addressdistance.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/v1/diagnostic")
@RequiredArgsConstructor
@Slf4j
public class DiagnosticController {

    private final WebClient yandexWebClient;

    @Value("${api.yandex.api-key}")
    private String yandexApiKey;

    @GetMapping("/yandex-raw")
    public Mono<String> testYandexRaw(@RequestParam String address) {
        log.info("Testing Yandex API raw for: {}", address);
        log.info("API Key: {}", yandexApiKey);

        String encodedAddress = URLEncoder.encode(address, StandardCharsets.UTF_8);
        log.info("Encoded address: {}", encodedAddress);

        return yandexWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .queryParam("apikey", yandexApiKey)
                        .queryParam("format", "json")
                        .queryParam("geocode", encodedAddress)
                        .queryParam("results", "1")
                        .build())
                .retrieve()
                .bodyToMono(String.class)
                .doOnSuccess(response -> {
                    log.info("Yandex raw response received");
                    log.debug("Yandex raw response: {}", response);
                })
                .doOnError(error -> log.error("Yandex error: {}", error.getMessage()));
    }

    @GetMapping("/yandex-test")
    public Mono<String> testYandexSimple() {
        log.info("Testing Yandex API with simple request");

        return yandexWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .queryParam("apikey", yandexApiKey)
                        .queryParam("format", "json")
                        .queryParam("geocode", "Москва")
                        .queryParam("results", "1")
                        .build())
                .retrieve()
                .bodyToMono(String.class)
                .doOnSuccess(response -> log.info("Yandex response: {}", response))
                .doOnError(error -> log.error("Yandex error: {}", error.getMessage()));
    }
}