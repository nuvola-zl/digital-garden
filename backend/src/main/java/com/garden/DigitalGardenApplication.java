package com.garden;

import com.garden.config.GardenProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
@EnableConfigurationProperties(GardenProperties.class)
public class DigitalGardenApplication {

    public static void main(String[] args) {
        SpringApplication.run(DigitalGardenApplication.class, args);
    }
}
