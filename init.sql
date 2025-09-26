-- =============================================
-- Database initial schema for app Animal Survey
-- =============================================

-- Tabella animali
CREATE TABLE animal (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    species VARCHAR(100) NOT NULL,
    breed VARCHAR(100),
    date_of_birth DATE,
    gender VARCHAR(10) CHECK (gender IN ('M', 'F', 'Unknown')),
    notes TEXT
);

-- Tabella posizioni degli animali
CREATE TABLE location (
    id BIGSERIAL PRIMARY KEY,
    animal_id BIGINT NOT NULL REFERENCES animal(id) ON DELETE CASCADE,
    latitude DECIMAL(10,7) NOT NULL,
    longitude DECIMAL(10,7) NOT NULL,
    timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    description TEXT
);

-- Tabella osservazioni sugli animali
CREATE TABLE observation (
    id BIGSERIAL PRIMARY KEY,
    animal_id BIGINT NOT NULL REFERENCES animal(id) ON DELETE CASCADE,
    observer_name VARCHAR(100),
    type VARCHAR(50) CHECK (type IN ('Health', 'Behavior', 'LocationUpdate', 'Other')),
    description TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Tabella dispositivi (opzionale)
CREATE TABLE device (
    id BIGSERIAL PRIMARY KEY,
    animal_id BIGINT NOT NULL REFERENCES animal(id) ON DELETE CASCADE,
    device_type VARCHAR(50),
    serial_number VARCHAR(100),
    installed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indici consigliati per velocizzare query su animali e posizioni
CREATE INDEX idx_location_animal_id ON location(animal_id);
CREATE INDEX idx_observation_animal_id ON observation(animal_id);
CREATE INDEX idx_device_animal_id ON device(animal_id);
