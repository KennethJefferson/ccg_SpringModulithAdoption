/**
 * Vet Module - Handles veterinarian-related services.
 *
 * This module listens for DogAdoptionEvent from the adoptions module
 * and schedules vet appointments for newly adopted dogs.
 *
 * Module Dependencies:
 * - Depends on: adoptions (for DogAdoptionEvent)
 *
 * Design:
 * - Event-driven: Reacts to adoption events, not direct method calls
 * - Decoupled: No compile-time dependency on adoption service internals
 * - Outbox Pattern: Uses @ApplicationModuleListener for reliable delivery
 *
 * Internal Types:
 * - DogTor: The veterinarian service (package-private)
 */
@org.springframework.modulith.ApplicationModule(
    allowedDependencies = {"adoptions"}  // Allowed to depend on adoptions module
)
package com.example.adoptions.vet;
