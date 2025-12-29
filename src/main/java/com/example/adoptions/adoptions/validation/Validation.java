package com.example.adoptions.adoptions.validation;

import org.springframework.stereotype.Component;

/**
 * Internal validation helper for the adoptions module.
 *
 * THIS IS A NESTED PACKAGE - IT'S AN IMPLEMENTATION DETAIL.
 *
 * Key point from the course:
 * Even though this class is public (required to use it from DogAdoptionService),
 * Spring Modulith will flag it as a violation if another module tries to use it.
 *
 * The module boundary is the ROOT package (com.example.adoptions.adoptions).
 * Anything in a nested package (like .validation) is considered internal.
 *
 * Try this to see it fail:
 * 1. Go to the vet module's DogTor class
 * 2. Try to inject this Validation class
 * 3. Run ModulithArchitectureTests
 * 4. It will fail with:
 *    "Module vet depends on non-exposed type Validation within module adoptions"
 */
@Component
public class Validation {

    /**
     * Validates that an owner name is acceptable.
     */
    public boolean isValidOwnerName(String owner) {
        if (owner == null || owner.isBlank()) {
            return false;
        }
        // Basic validation - at least 2 characters
        return owner.trim().length() >= 2;
    }

    /**
     * Validates that a dog ID is in the valid range.
     */
    public boolean isValidDogId(int dogId) {
        return dogId > 0;
    }
}
