package com.example.adoptions.adoptions;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Dog entity representing an adoptable dog.
 *
 * This is a record - immutable by design. When we need to update
 * the owner, we create a new Dog instance with the updated value.
 *
 * Note: This class is package-private (no 'public' modifier).
 * This is intentional - it's an implementation detail of the adoptions module.
 * Only the DogAdoptionEvent is public because it needs to be consumed
 * by other modules (like the vet module).
 */
@Table("dogs")
record Dog(
    @Id
    Integer id,
    String name,
    String owner,
    String description
) {
    /**
     * Creates a new Dog with an updated owner.
     * Records are immutable, so we return a new instance.
     *
     * @param newOwner the new owner's name
     * @return a new Dog instance with the updated owner
     */
    Dog withOwner(String newOwner) {
        return new Dog(this.id, this.name, newOwner, this.description);
    }
}
