package ru.dojo.addressdistance.repository;

import ru.dojo.addressdistance.entity.AddressRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface AddressRecordRepository extends JpaRepository<AddressRecord, Long> {

    Optional<AddressRecord> findByAddress(String address);

    @Query("SELECT a FROM AddressRecord a WHERE a.createdAt BETWEEN :start AND :end")
    List<AddressRecord> findByDateRange(@Param("start") LocalDateTime start,
                                        @Param("end") LocalDateTime end);

    @Query("SELECT AVG(a.distanceMeters) FROM AddressRecord a")
    Double calculateAverageDistance();
}
