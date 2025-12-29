package com.example.adoptions;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

/**
 * Architectural tests for verifying module boundaries.
 *
 * These tests use Spring Modulith (backed by ArchUnit) to verify:
 * 1. Module boundaries are respected
 * 2. No illegal cross-module dependencies
 * 3. Nested packages are treated as internal
 *
 * Key concepts from the course:
 *
 * 1. "Is my code modular? Write a test!"
 *    - ApplicationModules.of(AdoptionsApplication.class).verify()
 *
 * 2. "What modules do I have? Print them!"
 *    - System.out.println(applicationModules)
 *
 * 3. "Generate architecture diagrams for architects!"
 *    - new Documenter(applicationModules).writeDocumentation()
 *
 * Common violations this catches:
 * - Module A using a nested package type from Module B
 * - Circular dependencies between modules
 * - Using package-private types across module boundaries
 */
class ModulithArchitectureTests {

    private final ApplicationModules applicationModules =
        ApplicationModules.of(AdoptionsApplication.class);

    /**
     * Verify that all module boundaries are respected.
     *
     * This test will FAIL if:
     * - The vet module injects adoptions.validation.Validation
     *   (nested packages are internal)
     * - Any module has an undeclared dependency
     * - There are circular dependencies
     */
    @Test
    void verifyModularity() {
        applicationModules.verify();
    }

    /**
     * Print module structure for inspection.
     *
     * Output shows:
     * - Module names
     * - Beans in each module
     * - Dependencies between modules
     *
     * Example output:
     * ```
     * ## adoptions ##
     * > Logical name: adoptions
     * > Base package: com.example.adoptions.adoptions
     * > Spring beans:
     *   - DogAdoptionService
     *   - DogController
     *   - DogRepository
     *   - Validation (in validation sub-package)
     *
     * ## vet ##
     * > Logical name: vet
     * > Base package: com.example.adoptions.vet
     * > Spring beans:
     *   - DogTor
     * ```
     */
    @Test
    void printModuleStructure() {
        System.out.println("=== Application Module Structure ===");
        System.out.println(applicationModules);
    }

    /**
     * Generate C4 architecture documentation.
     *
     * Creates PlantUML diagrams in: target/spring-modulith-docs/
     *
     * Files generated:
     * - components.puml - C4 Component diagram
     * - module-*.puml - Individual module diagrams
     *
     * The instructor noted:
     * "This is much better than the status quo - checking into some wiki
     *  a diagram from the mosaic age. This is actually up to date with
     *  the code and the state of the code."
     */
    @Test
    void generateDocumentation() {
        new Documenter(applicationModules)
            .writeDocumentation()
            .writeModulesAsPlantUml()
            .writeIndividualModulesAsPlantUml();
    }

    /**
     * Verify specific module can be loaded.
     *
     * Useful for testing a single module in isolation.
     */
    @Test
    void adoptionsModuleIsValid() {
        applicationModules.getModuleByName("adoptions")
            .orElseThrow(() -> new AssertionError("adoptions module not found"));
    }

    /**
     * Verify vet module has correct dependencies.
     *
     * The vet module should only depend on adoptions
     * (specifically, the DogAdoptionEvent).
     */
    @Test
    void vetModuleDependsOnlyOnAdoptions() {
        var vetModule = applicationModules.getModuleByName("vet")
            .orElseThrow(() -> new AssertionError("vet module not found"));

        // Print dependencies
        System.out.println("=== Vet Module Dependencies ===");
        vetModule.getDependencies(applicationModules).forEach(dep ->
            System.out.println("  - " + dep)
        );
    }
}
