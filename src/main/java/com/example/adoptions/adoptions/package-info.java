/**
 * Adoptions Module - Handles dog adoption workflows.
 *
 * This is the root package of the adoptions module.
 *
 * Module Structure:
 * - Root types (Dog, DogRepository, etc.) are visible to Spring Modulith
 * - Nested packages (like .validation) are internal implementation details
 *
 * Public API:
 * - DogAdoptionEvent - The event that other modules can subscribe to
 *
 * All other types are package-private and should not be accessed
 * from outside this module.
 *
 * HTTP API:
 * - POST /dogs/{dogId}/adoptions?owner={name}
 * - GET /dogs/{dogId}
 * - GET /dogs
 * - GET /dogs/available
 */
@org.springframework.modulith.ApplicationModule(
    allowedDependencies = {}  // This module doesn't depend on any other modules
)
package com.example.adoptions.adoptions;
