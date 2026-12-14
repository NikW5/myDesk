
CREATE TABLE demo_session
(
    id UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    last_activity_at TIMESTAMP WITH TIME ZONE NOT NULL,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    status VARCHAR(20) NOT NULL,

    CONSTRAINT demo_session_primarykey
        PRIMARY KEY (id),

    CONSTRAINT demo_session_status_check
        CHECK (status IN ('ACTIVE', 'EXPIRED'))
);

CREATE INDEX idx_demo_session_expires_at
    ON demo_session (expires_at);

CREATE INDEX idx_demo_session_status
    ON demo_session (status);
