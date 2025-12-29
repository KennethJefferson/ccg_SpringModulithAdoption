package com.example.adoptions.vet;

import com.example.adoptions.adoptions.DogAdoptionEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Service;

/**
 * DogTor - Veterinarian service (Doctor for Dogs = DogTor).
 *
 * This is the VET MODULE - completely separate from adoptions.
 *
 * Key design decisions:
 * 1. Uses @ApplicationModuleListener instead of @EventListener
 *    - Events are tracked in the database (Outbox Pattern)
 *    - Missed events are replayed on restart
 *    - Completion is tracked in event_publication table
 *
 * 2. Listens for DogAdoptionEvent from the adoptions module
 *    - No direct dependency on DogAdoptionService
 *    - Decoupled via events
 *
 * 3. Package-private class
 *    - This is an internal implementation detail
 *    - No other module should inject this directly
 *
 * The Problem (Before Events):
 * ```java
 * class DogAdoptionService {
 *     private final DogTor dogTor;  // TIGHT COUPLING!
 *
 *     void adopt(...) {
 *         // business logic
 *         dogTor.schedule(dogId);  // BLOCKING! If this is slow, adopt is slow
 *     }
 * }
 * ```
 *
 * The Solution (With Events):
 * ```java
 * class DogAdoptionService {
 *     private final ApplicationEventPublisher publisher;
 *
 *     void adopt(...) {
 *         // business logic
 *         publisher.publishEvent(new DogAdoptionEvent(dogId));
 *         // Returns immediately! DogTor processes asynchronously
 *     }
 * }
 * ```
 */
@Service
class DogTor {

    private static final Logger log = LoggerFactory.getLogger(DogTor.class);

    /**
     * Handle dog adoption events by scheduling a vet appointment.
     *
     * @ApplicationModuleListener provides:
     * 1. Async processing - doesn't block the adoption service
     * 2. Transactional outbox - event tracked in database
     * 3. At-least-once delivery - replayed if incomplete on restart
     * 4. Completion tracking - marked complete after this method returns
     *
     * The event_publication table tracks:
     * - publication_date: When the event was published
     * - completion_date: When this listener finished (NULL until done)
     *
     * If the app crashes before completion_date is set, the event
     * will be reprocessed on restart (when republish-outstanding-events-on-restart=true)
     */
    @ApplicationModuleListener
    void onDogAdoption(DogAdoptionEvent event) {
        log.info("=== VET MODULE: Received adoption event ===");
        log.info("Dog ID: {}", event.dogId());
        log.info("Dog Name: {}", event.dogName());
        log.info("New Owner: {}", event.newOwner());

        // Simulate scheduling a vet appointment
        scheduleVetAppointment(event);

        log.info("=== VET MODULE: Vet appointment scheduled ===");
    }

    /**
     * Schedule a veterinarian appointment for the newly adopted dog.
     *
     * In a real application, this would:
     * - Check vet availability
     * - Create an appointment record
     * - Send notifications to owner and vet
     * - Integrate with calendar systems
     */
    private void scheduleVetAppointment(DogAdoptionEvent event) {
        log.info("Scheduling initial health check for dog: {} (ID: {})",
            event.dogName(), event.dogId());
        log.info("Appointment will be sent to new owner: {}", event.newOwner());

        // Simulate some processing time (but not 5 seconds like in the demo!)
        try {
            Thread.sleep(100); // Brief delay to simulate work
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        log.info("Vet appointment scheduled successfully for dog ID: {}", event.dogId());
    }
}
