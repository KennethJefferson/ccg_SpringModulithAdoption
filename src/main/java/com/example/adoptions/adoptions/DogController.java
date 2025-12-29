package com.example.adoptions.adoptions;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for dog adoption operations.
 *
 * Note: This is package-private (no 'public' modifier).
 * Controllers are internal implementation details - the HTTP API
 * is the public interface, not the Java class itself.
 *
 * Endpoints:
 * - POST /dogs/{dogId}/adoptions?owner={name} - Adopt a dog
 * - GET /dogs/{dogId} - Get a specific dog
 * - GET /dogs - List all dogs
 * - GET /dogs/available - List available dogs
 */
@RestController
@RequestMapping("/dogs")
class DogController {

    private final DogAdoptionService dogService;

    DogController(DogAdoptionService dogService) {
        this.dogService = dogService;
    }

    /**
     * Adopt a dog.
     *
     * Example:
     * curl -X POST "http://localhost:8080/dogs/45/adoptions?owner=JLong"
     */
    @PostMapping("/{dogId}/adoptions")
    ResponseEntity<Map<String, Object>> adopt(
            @PathVariable int dogId,
            @RequestParam String owner) {

        dogService.adopt(dogId, owner);

        return ResponseEntity.ok(Map.of(
            "status", "success",
            "message", "Dog " + dogId + " adopted by " + owner,
            "dogId", dogId,
            "owner", owner
        ));
    }

    /**
     * Get a dog by ID.
     *
     * Example:
     * curl http://localhost:8080/dogs/45
     */
    @GetMapping("/{dogId}")
    ResponseEntity<DogResponse> getById(@PathVariable int dogId) {
        return dogService.findById(dogId)
            .map(dog -> ResponseEntity.ok(DogResponse.from(dog)))
            .orElse(ResponseEntity.notFound().build());
    }

    /**
     * List all dogs.
     *
     * Example:
     * curl http://localhost:8080/dogs
     */
    @GetMapping
    List<DogResponse> getAll() {
        return dogService.findAll().stream()
            .map(DogResponse::from)
            .toList();
    }

    /**
     * List available dogs (not yet adopted).
     *
     * Example:
     * curl http://localhost:8080/dogs/available
     */
    @GetMapping("/available")
    List<DogResponse> getAvailable() {
        return dogService.findAvailableDogs().stream()
            .map(DogResponse::from)
            .toList();
    }

    /**
     * DTO for dog responses.
     * This is what we expose externally - not the internal Dog entity.
     */
    record DogResponse(
        int id,
        String name,
        String owner,
        String description,
        boolean available
    ) {
        static DogResponse from(Dog dog) {
            return new DogResponse(
                dog.id(),
                dog.name(),
                dog.owner(),
                dog.description(),
                dog.owner() == null
            );
        }
    }
}
