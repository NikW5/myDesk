ALTER TABLE kalendereintrag
    ALTER COLUMN benutzer_id DROP NOT NULL;

ALTER TABLE kalendereintrag
    ADD COLUMN demo_session_id UUID;

ALTER TABLE kalendereintrag
    ADD CONSTRAINT kalendereintrag_foreignkey_demo_session
        FOREIGN KEY (demo_session_id)
        REFERENCES demo_session (id);

CREATE INDEX idx_kalendereintrag_demo_session
    ON kalendereintrag (demo_session_id);