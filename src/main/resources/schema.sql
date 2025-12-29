-- =============================================================================
-- Spring Modulith Dog Adoption Service - Database Schema
-- =============================================================================

-- Dogs table for the adoptions module
CREATE TABLE IF NOT EXISTS dogs (
    id SERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    owner VARCHAR(255),
    description TEXT
);

-- Index for faster owner lookups
CREATE INDEX IF NOT EXISTS idx_dogs_owner ON dogs(owner);

-- Note: The event_publication table is created automatically by Spring Modulith
-- when spring.modulith.events.jdbc.schema-initialization=create is set.
-- It looks like this:
--
-- CREATE TABLE IF NOT EXISTS event_publication (
--     id UUID NOT NULL PRIMARY KEY,
--     listener_id VARCHAR(512) NOT NULL,
--     event_type VARCHAR(512) NOT NULL,
--     serialized_event TEXT NOT NULL,
--     publication_date TIMESTAMP NOT NULL,
--     completion_date TIMESTAMP
-- );
