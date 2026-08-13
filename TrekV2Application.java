package com.trek;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TrekV2Application {
    public static void main(String[] args) {
        SpringApplication.run(TrekV2Application.class, args);
    }
}
