package com.example.dsms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DistributedDatabaseSyncApplication {

    public static void main(String[] args) {
        SpringApplication.run(DistributedDatabaseSyncApplication.class, args);
    }
}