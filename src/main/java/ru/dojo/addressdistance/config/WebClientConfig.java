package ru.dojo.addressdistance.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Configuration
@Slf4j
public class WebClientConfig {

    @Value("${api.yandex.url}")
    private String yandexUrl;

    @Value("${api.dadata.url}")
    private String dadataUrl;

    @Value("${webclient.connect-timeout:5000}")
    private int connectTimeout;

    @Value("${webclient.read-timeout:10000}")
    private int readTimeout;

    @Value("${webclient.write-timeout:10000}")
    private int writeTimeout;

    @Bean
    public WebClient yandexWebClient() {
        return WebClient.builder()
                .baseUrl("https://geocode-maps.yandex.ru")
                .defaultHeader("Accept", "application/json")
                .defaultHeader("Accept-Charset", "UTF-8")
                .filter(logRequest())
                .filter(logResponse())
                .build();
    }

    @Bean
    public WebClient dadataWebClient() {
        return WebClient.builder()
                .baseUrl("https://suggestions.dadata.ru/suggestions/api/4_1/rs")
                .defaultHeader("Accept", "application/json")
                .defaultHeader("Accept-Charset", "UTF-8")
                .defaultHeader("Content-Type", "application/json; charset=UTF-8")
                .filter(logRequest())
                .filter(logResponse())
                .build();
    }

    private ExchangeFilterFunction logRequest() {
        return ExchangeFilterFunction.ofRequestProcessor(clientRequest -> {
            log.debug("Request: {} {}", clientRequest.method(), clientRequest.url());
            return Mono.just(clientRequest);
        });
    }

    private ExchangeFilterFunction logResponse() {
        return ExchangeFilterFunction.ofResponseProcessor(clientResponse -> {
            log.debug("Response status: {}", clientResponse.statusCode());
            return Mono.just(clientResponse);
        });
    }
}