package com.example.adoptions.adoptions;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.Scenario;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for the Dog Adoption Service.
 *
 * Uses Spring Modulith's @ApplicationModuleTest to:
 * 1. Bootstrap only the adoptions module (faster tests)
 * 2. Verify events are published correctly
 * 3. Test the module in isolation
 *
 * Uses Testcontainers for a real PostgreSQL database.
 */
@ApplicationModuleTest
@Testcontainers
class DogAdoptionServiceTests {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
        .withDatabaseName("testdb")
        .withUsername("test")
        .withPassword("test")
        .withInitScript("schema.sql");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    DogRepository dogRepository;

    @Autowired
    DogAdoptionService adoptionService;

    @Test
    void shouldAdoptDogAndPublishEvent(Scenario scenario) {
        // Given: A dog exists in the database
        var dog = new Dog(null, "TestDog", null, "A test dog for adoption");
        var savedDog = dogRepository.save(dog);

        // When: The dog is adopted
        // Then: A DogAdoptionEvent should be published
        scenario.stimulate(() -> adoptionService.adopt(savedDog.id(), "TestOwner"))
            .andWaitForEventOfType(DogAdoptionEvent.class)
            .matching(event -> event.dogId() == savedDog.id())
            .toArriveAndVerify(event -> {
                assertThat(event.dogId()).isEqualTo(savedDog.id());
                assertThat(event.newOwner()).isEqualTo("TestOwner");
                assertThat(event.dogName()).isEqualTo("TestDog");
            });
    }

    @Test
    void shouldUpdateDogOwnerInDatabase() {
        // Given: A dog without an owner
        var dog = new Dog(null, "Luna", null, "A friendly dog");
        var savedDog = dogRepository.save(dog);

        // When: The dog is adopted
        adoptionService.adopt(savedDog.id(), "NewOwner");

        // Then: The dog's owner should be updated in the database
        var updatedDog = dogRepository.findById(savedDog.id());
        assertThat(updatedDog).isPresent();
        assertThat(updatedDog.get().owner()).isEqualTo("NewOwner");
    }

    @Test
    void shouldFindAvailableDogs() {
        // Given: Dogs with and without owners
        dogRepository.save(new Dog(null, "Available1", null, "Available"));
        dogRepository.save(new Dog(null, "Adopted1", "SomeOwner", "Adopted"));
        dogRepository.save(new Dog(null, "Available2", null, "Available"));

        // When: Finding available dogs
        var available = adoptionService.findAvailableDogs();

        // Then: Only dogs without owners are returned
        assertThat(available).allMatch(d -> d.owner() == null);
    }
}
