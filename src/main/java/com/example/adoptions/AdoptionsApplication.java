package com.example.adoptions;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Spring Modulith Dog Adoption Service
 *
 * This application demonstrates:
 * - Modular monolith architecture with Spring Modulith
 * - Event-driven communication between modules
 * - The Outbox Pattern for reliable event delivery
 * - Architectural testing to verify module boundaries
 *
 * Key modules:
 * - adoptions: Handles dog adoption workflows
 * - vet: Schedules veterinarian appointments
 *
 * The modules communicate via Spring's ApplicationEventPublisher,
 * with events being tracked in the database using the Outbox Pattern.
 */
@SpringBootApplication
@EnableAsync  // Required for async event processing with @ApplicationModuleListener
public class AdoptionsApplication {

    public static void main(String[] args) {
        SpringApplication.run(AdoptionsApplication.class, args);
    }
}
