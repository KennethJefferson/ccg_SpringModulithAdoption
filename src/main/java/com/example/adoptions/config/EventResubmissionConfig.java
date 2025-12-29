package com.example.adoptions.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.modulith.events.IncompleteEventPublications;

/**
 * Configuration for manual event resubmission.
 *
 * This demonstrates how to programmatically resubmit incomplete events,
 * beyond just using spring.modulith.republish-outstanding-events-on-restart=true.
 *
 * Use cases for manual resubmission:
 * 1. Scheduled job to clean up stuck events
 * 2. Admin endpoint to force reprocessing
 * 3. After fixing a bug that caused events to fail
 *
 * WARNING about clustering:
 * If you have multiple instances of this app running, ALL of them
 * will try to resubmit the same events on restart. This can cause
 * duplicate processing.
 *
 * Solutions:
 * 1. Make your event handlers idempotent
 * 2. Use a distributed lock (e.g., Spring Integration's LockRegistry)
 * 3. Have only one instance handle resubmission
 *
 * Example with Spring Integration LockRegistry:
 * ```java
 * lockRegistry.tryAcquire("event-resubmit-lock", () -> {
 *     // Only one node in the cluster runs this
 *     eventPublications.resubmitIncompletePublications(...);
 * });
 * ```
 */
@Configuration
class EventResubmissionConfig {

    private static final Logger log = LoggerFactory.getLogger(EventResubmissionConfig.class);

    /**
     * On startup, log information about any incomplete event publications.
     *
     * Note: Actual resubmission is handled by
     * spring.modulith.republish-outstanding-events-on-restart=true
     * This bean is just for logging/monitoring.
     */
    @Bean
    ApplicationRunner eventPublicationMonitor(IncompleteEventPublications incompletePublications) {
        return args -> {
            var incomplete = incompletePublications.findAll().toList();

            if (incomplete.isEmpty()) {
                log.info("No incomplete event publications found.");
            } else {
                log.warn("Found {} incomplete event publication(s):", incomplete.size());

                incomplete.forEach(publication -> {
                    log.warn("  - Event Type: {}", publication.getEvent().getClass().getSimpleName());
                    log.warn("    Target Identifier: {}", publication.getTargetIdentifier());
                    log.warn("    Publication Date: {}", publication.getPublicationDate());
                    log.warn("    Event: {}", publication.getEvent());
                });

                log.info("These will be automatically resubmitted if " +
                    "spring.modulith.republish-outstanding-events-on-restart=true");
            }
        };
    }

    /*
     * Example: Manual resubmission (commented out - use property instead)
     *
     * @Bean
     * ApplicationRunner manualEventResubmission(IncompleteEventPublications publications) {
     *     return args -> {
     *         publications.resubmitIncompletePublications(
     *             publication -> !publication.isCompleted()
     *         );
     *     };
     * }
     */
}
