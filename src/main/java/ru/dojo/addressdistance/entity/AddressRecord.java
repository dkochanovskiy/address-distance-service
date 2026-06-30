package ru.dojo.addressdistance.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "address_records")
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddressRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "address", nullable = false, length = 500)
    private String address;

    @Column(name = "yandex_lat")
    private Double yandexLat;

    @Column(name = "yandex_lon")
    private Double yandexLon;

    @Column(name = "dadata_lat")
    private Double dadataLat;

    @Column(name = "dadata_lon")
    private Double dadataLon;

    @Column(name = "distance_meters")
    private Double distanceMeters;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreatedDate
    private LocalDateTime createdAt;

    @Column(name = "raw_yandex_response", columnDefinition = "TEXT")
    private String rawYandexResponse;

    @Column(name = "raw_dadata_response", columnDefinition = "TEXT")
    private String rawDadataResponse;
}
