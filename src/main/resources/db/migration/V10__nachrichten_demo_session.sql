ALTER TABLE nachricht
    ADD COLUMN demo_session_id UUID;

ALTER TABLE nachricht
    ADD CONSTRAINT nachricht_foreignkey_demo_session
        FOREIGN KEY (demo_session_id)
        REFERENCES demo_session (id);

CREATE INDEX idx_nachricht_demo_session
    ON nachricht (demo_session_id);
