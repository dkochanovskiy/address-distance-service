package ru.dojo.addressdistance.controller;

import ru.dojo.addressdistance.dto.AddressRequest;
import ru.dojo.addressdistance.dto.AddressResponse;
import ru.dojo.addressdistance.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/address")
@RequiredArgsConstructor
@Slf4j
public class AddressController {

    private final AddressService addressService;

    @PostMapping("/geocode")
    public Mono<ResponseEntity<AddressResponse>> geocodeAddress(@Valid @RequestBody AddressRequest request) {
        log.info("Received geocode request for: {}", request.getAddress());

        return addressService.processAddress(request)
                .map(ResponseEntity::ok)
                .doOnSuccess(response -> log.info("Successfully processed address: {}", request.getAddress()))
                .doOnError(error -> log.error("Failed to process address: {}", request.getAddress(), error));
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Service is healthy");
    }
}
