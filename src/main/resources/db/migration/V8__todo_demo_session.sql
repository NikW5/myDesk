ALTER TABLE todo
ADD COLUMN demo_session_id UUID;

ALTER TABLE todo
ADD CONSTRAINT todo_foreignkey_demo_session
    FOREIGN KEY (demo_session_id)
    REFERENCES demo_session (id);

CREATE INDEX idx_todo_demo_session
    ON todo (demo_session_id);