CREATE TABLE outbox_events (
    id UUID PRIMARY KEY,
    aggregate_type VARCHAR(64) NOT NULL,
    aggregate_id UUID NOT NULL,
    event_type VARCHAR(64) NOT NULL,
    event_version INTEGER NOT NULL DEFAULT 1,
    topic VARCHAR(128) NOT NULL,
    partition_key VARCHAR(128) NOT NULL,
    payload JSONB NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    retry_count INTEGER NOT NULL DEFAULT 0,
    last_error TEXT,
    next_retry_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    published_at TIMESTAMPTZ
);

CREATE INDEX idx_outbox_pending_poll ON outbox_events (status, next_retry_at, created_at)
    WHERE status IN ('PENDING', 'RETRY');

CREATE TABLE processed_events (
    event_id UUID NOT NULL,
    consumer_group VARCHAR(128) NOT NULL,
    event_type VARCHAR(64) NOT NULL,
    processed_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (event_id, consumer_group)
);

CREATE TABLE failed_events (
    id UUID PRIMARY KEY,
    event_id UUID,
    topic VARCHAR(128) NOT NULL,
    dlq_topic VARCHAR(160) NOT NULL,
    partition_key VARCHAR(128),
    consumer_group VARCHAR(128) NOT NULL,
    event_type VARCHAR(64),
    payload TEXT NOT NULL,
    error_message TEXT,
    retry_count INTEGER NOT NULL DEFAULT 0,
    replayed BOOLEAN NOT NULL DEFAULT FALSE,
    replayed_at TIMESTAMPTZ,
    failed_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_failed_events_replayed ON failed_events (replayed, failed_at DESC);

CREATE TABLE activity_analytics (
    category VARCHAR(32) PRIMARY KEY,
    activities_created BIGINT NOT NULL DEFAULT 0,
    activities_cancelled BIGINT NOT NULL DEFAULT 0,
    join_requests_submitted BIGINT NOT NULL DEFAULT 0,
    join_requests_approved BIGINT NOT NULL DEFAULT 0,
    join_requests_rejected BIGINT NOT NULL DEFAULT 0,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
