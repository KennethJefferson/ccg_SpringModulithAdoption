package com.example.adoptions.adoptions;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service handling dog adoption business logic.
 *
 * Key design decisions:
 * 1. Package-private (no 'public') - internal to adoptions module
 * 2. Uses ApplicationEventPublisher for inter-module communication
 * 3. @Transactional ensures database writes and event publishing
 *    are part of the same transaction (Outbox Pattern)
 *
 * Why event-driven?
 * - Before: dogTor.schedule(dogId) - tight coupling to vet module
 * - After: publisher.publishEvent(new DogAdoptionEvent(dogId)) - loose coupling
 *
 * The vet module listens for DogAdoptionEvent but this service
 * doesn't know or care about that. The modules are decoupled.
 */
@Service
@Transactional
class DogAdoptionService {

    private static final Logger log = LoggerFactory.getLogger(DogAdoptionService.class);

    private final DogRepository dogRepository;
    private final ApplicationEventPublisher publisher;

    DogAdoptionService(DogRepository dogRepository, ApplicationEventPublisher publisher) {
        this.dogRepository = dogRepository;
        this.publisher = publisher;
    }

    /**
     * Adopt a dog by assigning an owner.
     *
     * This method:
     * 1. Finds the dog by ID
     * 2. Updates the owner in the database
     * 3. Publishes a DogAdoptionEvent
     *
     * The event is published within the same transaction as the database update.
     * Spring Modulith's Outbox Pattern ensures the event is stored in the
     * event_publication table and will be delivered even if the app crashes.
     *
     * @param dogId the ID of the dog to adopt
     * @param newOwner the name of the new owner
     * @throws IllegalArgumentException if the dog is not found
     */
    void adopt(int dogId, String newOwner) {
        Optional<Dog> optionalDog = dogRepository.findById(dogId);

        if (optionalDog.isPresent()) {
            Dog dog = optionalDog.get();
            Dog updatedDog = dog.withOwner(newOwner);
            dogRepository.save(updatedDog);

            log.info("Adopted dog {} (ID: {}) to owner: {}", dog.name(), dogId, newOwner);

            // Publish event for other modules to react to
            // This uses Event-Carried State Transfer - includes all relevant info
            publisher.publishEvent(new DogAdoptionEvent(dogId, dog.name(), newOwner));
        } else {
            throw new IllegalArgumentException("Dog not found with ID: " + dogId);
        }
    }

    /**
     * Find a dog by ID.
     */
    Optional<Dog> findById(int dogId) {
        return dogRepository.findById(dogId);
    }

    /**
     * Get all available dogs (not yet adopted).
     */
    List<Dog> findAvailableDogs() {
        return dogRepository.findByOwnerIsNull();
    }

    /**
     * Get all dogs.
     */
    List<Dog> findAll() {
        return dogRepository.findAll();
    }
}
