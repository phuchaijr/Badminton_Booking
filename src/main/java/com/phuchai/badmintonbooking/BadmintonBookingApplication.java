package com.phuchai.badmintonbooking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class BadmintonBookingApplication {

    public static void main(String[] args) {
        SpringApplication.run(
                BadmintonBookingApplication.class,
                args
        );
    }
}