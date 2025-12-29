package com.example.adoptions.adoptions;

import org.springframework.data.repository.ListCrudRepository;

import java.util.List;

/**
 * Repository for Dog entities using Spring Data JDBC.
 *
 * Spring Data JDBC is lighter than JPA - no lazy loading, no caching,
 * no dirty checking. Simple and predictable.
 *
 * Note: Package-private - this is an internal implementation detail
 * of the adoptions module.
 */
interface DogRepository extends ListCrudRepository<Dog, Integer> {

    /**
     * Find all dogs that have not been adopted yet (owner is null).
     */
    List<Dog> findByOwnerIsNull();

    /**
     * Find all dogs adopted by a specific owner.
     */
    List<Dog> findByOwner(String owner);
}
