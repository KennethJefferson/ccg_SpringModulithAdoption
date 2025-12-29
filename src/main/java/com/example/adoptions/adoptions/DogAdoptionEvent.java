package com.example.adoptions.adoptions;

/**
 * Event published when a dog is adopted.
 *
 * THIS IS THE ONLY INTENTIONALLY PUBLIC TYPE in the adoptions module.
 *
 * Why is this public?
 * - Other modules (like vet) need to listen for this event
 * - Events are the API contract between modules
 * - This enables loose coupling - modules don't call each other directly
 *
 * This follows Martin Fowler's "Event-Carried State Transfer" pattern:
 * The event contains all the information the consumer needs to act,
 * avoiding the need for the consumer to query back to the producer.
 *
 * For externalization to Kafka/RabbitMQ, you can add:
 * @Externalized("topic-name")  // for Kafka
 * @Externalized("exchange-name")  // for RabbitMQ
 * @Externalized("channel-name")  // for Spring Integration
 */
public record DogAdoptionEvent(
    int dogId,
    String dogName,
    String newOwner
) {
    /**
     * Simple constructor when only dogId is needed.
     * Used for event notification style (fact of change, not details).
     */
    public DogAdoptionEvent(int dogId) {
        this(dogId, null, null);
    }
}
