CREATE EXTENSION IF NOT EXISTS postgis;

CREATE OR REPLACE FUNCTION sync_location_geography()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.latitude IS NOT NULL AND NEW.longitude IS NOT NULL THEN
        NEW.location := ST_SetSRID(ST_MakePoint(NEW.longitude, NEW.latitude), 4326)::geography;
    ELSE
        NEW.location := NULL;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TABLE users (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(32) NOT NULL DEFAULT 'USER',
    bio VARCHAR(500),
    profile_image VARCHAR(512),
    city VARCHAR(120),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    location GEOGRAPHY(Point, 4326),
    notifications_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    notification_radius_km INTEGER NOT NULL DEFAULT 10,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TRIGGER trg_users_sync_location
    BEFORE INSERT OR UPDATE OF latitude, longitude ON users
    FOR EACH ROW
    EXECUTE FUNCTION sync_location_geography();

CREATE INDEX idx_users_location_gist ON users USING GIST (location);
CREATE INDEX idx_users_city_lower ON users (LOWER(city));

CREATE TABLE user_interests (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    interest VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id, interest)
);

CREATE INDEX idx_user_interests_interest ON user_interests (interest);

CREATE TABLE refresh_tokens (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_hash VARCHAR(128) NOT NULL UNIQUE,
    family_id UUID NOT NULL,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    replaced_by_token_hash VARCHAR(128),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens (user_id);
CREATE INDEX idx_refresh_tokens_family_id ON refresh_tokens (family_id);

CREATE TABLE activities (
    id UUID PRIMARY KEY,
    creator_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(160) NOT NULL,
    description TEXT NOT NULL,
    category VARCHAR(32) NOT NULL,
    city VARCHAR(120),
    location_name VARCHAR(255) NOT NULL,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    location GEOGRAPHY(Point, 4326),
    start_time TIMESTAMPTZ NOT NULL,
    end_time TIMESTAMPTZ NOT NULL,
    max_participants INTEGER NOT NULL CHECK (max_participants >= 1),
    available_slots INTEGER NOT NULL CHECK (available_slots >= 0 AND available_slots <= max_participants),
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT chk_activity_times CHECK (end_time > start_time)
);

CREATE TRIGGER trg_activities_sync_location
    BEFORE INSERT OR UPDATE OF latitude, longitude ON activities
    FOR EACH ROW
    EXECUTE FUNCTION sync_location_geography();

CREATE INDEX idx_activities_location_gist ON activities USING GIST (location);
CREATE INDEX idx_activities_status_start ON activities (status, start_time);
CREATE INDEX idx_activities_category_status ON activities (category, status);
CREATE INDEX idx_activities_creator_id ON activities (creator_id);

CREATE TABLE join_requests (
    id UUID PRIMARY KEY,
    activity_id UUID NOT NULL REFERENCES activities(id) ON DELETE CASCADE,
    requester_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    message VARCHAR(500),
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_join_request_activity_requester UNIQUE (activity_id, requester_id)
);

CREATE INDEX idx_join_requests_activity_status ON join_requests (activity_id, status);
CREATE INDEX idx_join_requests_requester_status ON join_requests (requester_id, status);
