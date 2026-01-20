-- Idempotency Keys
CREATE TABLE IF NOT EXISTS idempotency_keys (
    id BIGSERIAL PRIMARY KEY,
    key VARCHAR(128) UNIQUE NOT NULL,
    request_hash TEXT NOT NULL,
    response_body TEXT,
    status VARCHAR(30),
    created_at TIMESTAMP DEFAULT now()
);

-- Webhook Delivery Logs
CREATE TABLE IF NOT EXISTS webhook_logs (
    id BIGSERIAL PRIMARY KEY,
    event_type VARCHAR(50),
    payload JSONB,
    target_url TEXT,
    status VARCHAR(30),
    retry_count INT DEFAULT 0,
    last_error TEXT,
    created_at TIMESTAMP DEFAULT now()
);

-- Refunds Table
CREATE TABLE IF NOT EXISTS refunds (
    id VARCHAR(64) PRIMARY KEY,
    payment_id VARCHAR(64),
    amount INTEGER,
    status VARCHAR(30),
    reason TEXT,
    created_at TIMESTAMP DEFAULT now()
);

-- Job Queue Tracker
CREATE TABLE IF NOT EXISTS job_queue (
    id BIGSERIAL PRIMARY KEY,
    job_type VARCHAR(50),
    payload JSONB,
    status VARCHAR(30),
    retries INT DEFAULT 0,
    last_error TEXT,
    created_at TIMESTAMP DEFAULT now()
);
