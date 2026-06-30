package ru.dojo.addressdistance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class AddressDistanceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AddressDistanceApplication.class, args);
    }
}